package com.moni.app.asset;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import javafx.scene.image.Image;

/** Loads and validates either the packaged Moni sprites or a user-selected sprite folder. */
public final class MoniAssetLoader {
    private static final int REQUIRED_WIDTH = 512;
    private static final int REQUIRED_HEIGHT = 160;

    public MoniAssetSet loadDefault() {
        return new MoniAssetSet(
                loadResource("moni_idle.png"),
                loadResource("moni_grab.png"),
                loadResource("moni_walk_left.png"),
                loadResource("moni_walk_right.png"),
                loadResource("moni_walk_up.png"),
                loadResource("moni_walk_down.png"),
                loadResource("moni_sleep.png"),
                loadResource("moni_talk.png")
        );
    }

    public MoniAssetSet loadDirectory(Path directory) {
        Path checkedDirectory = Objects.requireNonNull(directory, "directory must not be null");
        if (!Files.isDirectory(checkedDirectory)) {
            throw new IllegalArgumentException("선택한 에셋 폴더를 찾을 수 없습니다.");
        }
        return new MoniAssetSet(
                loadFile(checkedDirectory, "moni_idle.png"),
                loadFile(checkedDirectory, "moni_grab.png"),
                loadFile(checkedDirectory, "moni_walk_left.png"),
                loadFile(checkedDirectory, "moni_walk_right.png"),
                loadFile(checkedDirectory, "moni_walk_up.png"),
                loadFile(checkedDirectory, "moni_walk_down.png"),
                loadFile(checkedDirectory, "moni_sleep.png"),
                loadFile(checkedDirectory, "moni_talk.png")
        );
    }

    public MoniAssetSet loadConfigured(String assetDirectory) {
        String checkedDirectory = Objects.requireNonNull(
                assetDirectory,
                "assetDirectory must not be null"
        ).strip();
        return checkedDirectory.isEmpty()
                ? loadDefault()
                : loadDirectory(Path.of(checkedDirectory));
    }

    private Image loadResource(String fileName) {
        URL resource = MoniAssetLoader.class.getResource("/moni/" + fileName);
        if (resource == null) {
            throw new IllegalStateException("기본 에셋 파일이 없습니다: " + fileName);
        }
        return validateImage(new Image(resource.toExternalForm(), false), fileName);
    }

    private Image loadFile(Path directory, String fileName) {
        Path file = directory.resolve(fileName);
        if (!Files.isRegularFile(file)) {
            throw new IllegalArgumentException(fileName + " 파일이 없습니다.");
        }
        return validateImage(new Image(file.toUri().toString(), false), fileName);
    }

    private Image validateImage(Image image, String fileName) {
        if (image.isError()) {
            throw new IllegalArgumentException(fileName + " 파일을 불러올 수 없습니다.");
        }
        if (image.getWidth() != REQUIRED_WIDTH || image.getHeight() != REQUIRED_HEIGHT) {
            throw new IllegalArgumentException(fileName + " 파일은 512×160 크기여야 합니다.");
        }
        return image;
    }
}
