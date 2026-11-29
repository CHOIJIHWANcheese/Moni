package com.moni.app.menu;

import java.awt.AWTException;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Optional;

import javax.imageio.ImageIO;

/** Launches Windows' snipping overlay and saves the next clipboard image as a PNG. */
final class ScreenCaptureService {
    private static final Duration CAPTURE_TIMEOUT = Duration.ofMinutes(2);
    private static final Duration POLL_INTERVAL = Duration.ofMillis(250);
    private static final DateTimeFormatter FILE_TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    void launch() {
        try {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            int existingImageFingerprint = clipboardImage(clipboard)
                    .map(ScreenCaptureService::imageFingerprint)
                    .orElse(0);
            openWindowsScreenCaptureTool();
            Thread.ofVirtual().name("moni-screen-capture-saver").start(
                    () -> waitForCaptureAndSave(clipboard, existingImageFingerprint)
            );
        } catch (AWTException | RuntimeException exception) {
            System.err.println("[Moni] 화면 캡처 도구를 실행하지 못했습니다: " + exception.getMessage());
        }
    }

    private static void openWindowsScreenCaptureTool() throws AWTException {
        Robot robot = new Robot();
        robot.keyPress(KeyEvent.VK_WINDOWS);
        robot.keyPress(KeyEvent.VK_SHIFT);
        robot.keyPress(KeyEvent.VK_S);
        robot.keyRelease(KeyEvent.VK_S);
        robot.keyRelease(KeyEvent.VK_SHIFT);
        robot.keyRelease(KeyEvent.VK_WINDOWS);
    }

    private static void waitForCaptureAndSave(Clipboard clipboard, int existingImageFingerprint) {
        long deadlineNanos = System.nanoTime() + CAPTURE_TIMEOUT.toNanos();
        while (System.nanoTime() < deadlineNanos) {
            Optional<BufferedImage> image = clipboardImage(clipboard);
            if (image.isPresent() && imageFingerprint(image.get()) != existingImageFingerprint) {
                try {
                    Path savedFile = saveCapture(image.get());
                    System.out.println("[Moni] 화면 캡처 저장 완료: " + savedFile);
                } catch (IOException exception) {
                    System.err.println("[Moni] 화면 캡처를 저장하지 못했습니다: " + exception.getMessage());
                }
                return;
            }

            try {
                Thread.sleep(POLL_INTERVAL);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static Optional<BufferedImage> clipboardImage(Clipboard clipboard) {
        try {
            Transferable contents = clipboard.getContents(null);
            if (contents == null || !contents.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                return Optional.empty();
            }
            Object image = contents.getTransferData(DataFlavor.imageFlavor);
            return image instanceof Image awtImage
                    ? Optional.of(toBufferedImage(awtImage))
                    : Optional.empty();
        } catch (Exception exception) {
            return Optional.empty();
        }
    }

    private static Path saveCapture(BufferedImage image) throws IOException {
        Path directory = Path.of(System.getProperty("user.home"), "Pictures", "Moni Screenshots");
        Files.createDirectories(directory);
        Path output = Files.createTempFile(
                directory,
                "Moni_" + FILE_TIMESTAMP.format(LocalDateTime.now()) + "_",
                ".png"
        );
        ImageIO.write(image, "png", output.toFile());
        return output;
    }

    private static BufferedImage toBufferedImage(Image image) {
        BufferedImage bufferedImage = new BufferedImage(
                image.getWidth(null), image.getHeight(null), BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D graphics = bufferedImage.createGraphics();
        try {
            graphics.drawImage(image, 0, 0, null);
        } finally {
            graphics.dispose();
        }
        return bufferedImage;
    }

    private static int imageFingerprint(BufferedImage image) {
        return 31 * (31 * image.getWidth() + image.getHeight())
                + Arrays.hashCode(image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth()));
    }
}
