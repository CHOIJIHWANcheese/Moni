package com.moni.app.asset;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MoniAssetLoaderTest {
    @Test
    void anIncompleteAssetFolderIsRejected(@TempDir Path directory) {
        MoniAssetLoader loader = new MoniAssetLoader();

        assertThrows(IllegalArgumentException.class, () -> loader.loadDirectory(directory));
    }
}
