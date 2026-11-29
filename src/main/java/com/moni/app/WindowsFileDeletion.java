package com.moni.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinDef.DWORD;
import com.sun.jna.platform.win32.WinError;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.platform.win32.WinNT.HANDLE;

/** Pins the file named in the confirmation dialog until Moni releases or deletes it. */
final class WindowsFileDeletion implements AutoCloseable {
    private static final int FILE_DISPOSITION_INFO = 4;
    private static final int FILE_ATTRIBUTE_TAG_INFO = 9;
    private static final int UNSUPPORTED_ATTRIBUTES = WinNT.FILE_ATTRIBUTE_DIRECTORY
            | WinNT.FILE_ATTRIBUTE_REPARSE_POINT;
    private static final String UNSUPPORTED_FILE = "폴더나 링크는 삭제할 수 없습니다. 일반 파일 한 개를 놓아 주세요.";

    private final Path path;
    private final HANDLE handle;

    private WindowsFileDeletion(Path path, HANDLE handle) {
        this.path = path;
        this.handle = handle;
    }

    static WindowsFileDeletion open(Path droppedPath) throws IOException {
        if (!System.getProperty("os.name", "").startsWith("Windows")) {
            throw new IOException("파일 드롭 삭제는 Windows에서 사용할 수 있습니다.");
        }

        Path path = droppedPath.toAbsolutePath().normalize();
        if (path.getParent() == null || !isLocalDrive(path.getRoot())) {
            throw new IOException("로컬 드라이브의 일반 파일만 삭제할 수 있습니다.");
        }
        if (!Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS).isRegularFile()) {
            throw new IOException(UNSUPPORTED_FILE);
        }

        Path parent = path.getParent().toRealPath();
        if (!isLocalDrive(parent.getRoot())) {
            throw new IOException("로컬 드라이브의 일반 파일만 삭제할 수 있습니다.");
        }

        // Hold the same file open without sharing until the user has made a choice.
        // OPEN_REPARSE_POINT prevents a replacement symlink from redirecting the handle.
        HANDLE handle = Kernel32.INSTANCE.CreateFile(
                "\\\\?\\" + parent.resolve(path.getFileName()),
                WinNT.DELETE | WinNT.FILE_READ_ATTRIBUTES,
                0,
                null,
                WinNT.OPEN_EXISTING,
                WinNT.FILE_FLAG_OPEN_REPARSE_POINT,
                null
        );
        if (WinBase.INVALID_HANDLE_VALUE.equals(handle)) {
            throw fileError(Native.getLastError());
        }

        boolean accepted = false;
        try {
            ensureRegularFile(handle);
            accepted = true;
            return new WindowsFileDeletion(path, handle);
        } finally {
            if (!accepted) {
                Kernel32.INSTANCE.CloseHandle(handle);
            }
        }
    }

    Path path() {
        return path;
    }

    void markForDeletion() throws IOException {
        ensureRegularFile(handle);
        // FILE_DISPOSITION_INFO contains one Windows BOOLEAN.
        try (Memory disposition = new Memory(1)) {
            disposition.setByte(0, (byte) 1);
            if (!Kernel32.INSTANCE.SetFileInformationByHandle(
                    handle, FILE_DISPOSITION_INFO, disposition, new DWORD(disposition.size()))) {
                throw fileError(Native.getLastError());
            }
        }
    }

    @Override
    public void close() throws IOException {
        if (!Kernel32.INSTANCE.CloseHandle(handle)) {
            throw fileError(Native.getLastError());
        }
    }

    private static boolean isLocalDrive(Path root) {
        if (root == null || root.toString().length() != 3 || root.toString().charAt(1) != ':') {
            return false;
        }
        int driveType = Kernel32.INSTANCE.GetDriveType(root.toString());
        return driveType == WinBase.DRIVE_FIXED || driveType == WinBase.DRIVE_REMOVABLE;
    }

    private static void ensureRegularFile(HANDLE handle) throws IOException {
        var info = new WinBase.FILE_ATTRIBUTE_TAG_INFO();
        if (!Kernel32.INSTANCE.GetFileInformationByHandleEx(
                handle, FILE_ATTRIBUTE_TAG_INFO, info.getPointer(), new DWORD(info.size()))) {
            throw fileError(Native.getLastError());
        }
        info.read();
        if ((info.FileAttributes & UNSUPPORTED_ATTRIBUTES) != 0) {
            throw new IOException(UNSUPPORTED_FILE);
        }
    }

    private static IOException fileError(int error) {
        return switch (error) {
            case WinError.ERROR_FILE_NOT_FOUND, WinError.ERROR_PATH_NOT_FOUND ->
                    new IOException("파일을 찾을 수 없습니다.");
            case WinError.ERROR_ACCESS_DENIED, WinError.ERROR_SHARING_VIOLATION, WinError.ERROR_LOCK_VIOLATION ->
                    new IOException("파일이 사용 중이거나 삭제 권한이 없습니다.");
            default -> new IOException("파일을 처리하지 못했습니다. Windows 오류 " + error);
        };
    }
}
