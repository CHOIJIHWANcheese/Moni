package com.moni.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

@EnabledOnOs(OS.WINDOWS)
class WindowsFileDeletionTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void releasingTheFileWithoutApprovalKeepsItIntact() throws IOException {
        Path file = Files.writeString(temporaryDirectory.resolve("cancel-test.txt"), "keep");

        try (var pending = WindowsFileDeletion.open(file)) {
            assertEquals(file, pending.path());
        }

        assertEquals("keep", Files.readString(file));
    }

    @Test
    void confirmedDeletionRemovesOnlyTheSelectedFile() throws IOException {
        Path selected = Files.writeString(temporaryDirectory.resolve("삭제 테스트.txt"), "selected");
        Path neighbor = Files.writeString(temporaryDirectory.resolve("neighbor.txt"), "keep");

        try (var pending = WindowsFileDeletion.open(selected)) {
            pending.markForDeletion();
        }

        assertFalse(Files.exists(selected));
        assertEquals("keep", Files.readString(neighbor));
    }

    @Test
    void directoriesAreRejected() throws IOException {
        Path folder = Files.createDirectory(temporaryDirectory.resolve("test-folder"));

        assertThrows(IOException.class, () -> WindowsFileDeletion.open(folder));
        assertTrue(Files.isDirectory(folder));
    }
}
