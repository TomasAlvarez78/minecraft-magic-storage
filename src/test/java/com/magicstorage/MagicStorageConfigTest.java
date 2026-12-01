package com.magicstorage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.magicstorage.config.MagicStorageConfig;
import com.magicstorage.config.MagicStorageConfigManager;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MagicStorageConfigTest {
    @Test
    void defaultsHaveExpectedValues() {
        MagicStorageConfig cfg = MagicStorageConfig.defaults();
        assertEquals(10, cfg.radius);
        assertTrue(cfg.excludeHotbar);
        assertTrue(cfg.highlightEnabled);
        assertEquals(0xFFD54F, cfg.highlightColorRgb);
        assertTrue(cfg.playFeedbackSound);
        assertFalse(cfg.enableCopperChests);
        assertFalse(cfg.enableBarrels);
        assertFalse(cfg.enableShulkerBoxes);
    }

    @Test
    void sanitizeClampsRadiusAndMasksColor() {
        MagicStorageConfig tooLow = new MagicStorageConfig(-5, false, true, 0xFF112233, false);
        assertEquals(MagicStorageConfig.MIN_RADIUS, tooLow.radius);
        assertEquals(0x112233, tooLow.highlightColorRgb);

        MagicStorageConfig tooHigh = new MagicStorageConfig(999, true, false, 0xABCDEF, true, true, true, true);
        assertEquals(MagicStorageConfig.MAX_RADIUS, tooHigh.radius);
        assertEquals(0xABCDEF, tooHigh.highlightColorRgb);
        assertTrue(tooHigh.enableCopperChests);
        assertTrue(tooHigh.enableBarrels);
        assertTrue(tooHigh.enableShulkerBoxes);
    }

    @Test
    void parseHexRgbHandlesValidAndInvalidInputs() {
        assertEquals(0xFFD54F, MagicStorageConfig.parseHexRgb("#FFD54F"));
        assertEquals(0x00FFAA, MagicStorageConfig.parseHexRgb("00ffaa"));
        assertEquals(0x123456, MagicStorageConfig.parseHexRgb("0x123456"));
        assertNull(MagicStorageConfig.parseHexRgb(""));
        assertNull(MagicStorageConfig.parseHexRgb("#12345"));
        assertNull(MagicStorageConfig.parseHexRgb("#GGGGGG"));
        assertNull(MagicStorageConfig.parseHexRgb(null));
    }

    @Test
    void jsonSaveAndLoadRoundTripsCleanly(@TempDir Path tempDir) {
        Path configPath = tempDir.resolve("magic_storage.json");
        MagicStorageConfig expected = new MagicStorageConfig(16, false, true, 0x33CCFF, false, true, true, false);

        MagicStorageConfigManager.saveTo(configPath, expected);
        assertTrue(Files.exists(configPath));

        MagicStorageConfig loaded = MagicStorageConfigManager.loadFrom(configPath);
        assertEquals(expected, loaded);
        assertFalse(loaded.excludeHotbar);
        assertFalse(loaded.playFeedbackSound);
        assertTrue(loaded.enableCopperChests);
        assertTrue(loaded.enableBarrels);
        assertFalse(loaded.enableShulkerBoxes);
    }

    @Test
    void legacyV010JsonDefaultsExtraContainersToFalse(@TempDir Path tempDir) throws Exception {
        Path configPath = tempDir.resolve("magic_storage.json");
        Files.writeString(
            configPath,
            "{\"radius\": 12, \"excludeHotbar\": true, \"highlightEnabled\": true, \"highlightColorRgb\": 16766287, \"playFeedbackSound\": true}",
            StandardCharsets.UTF_8
        );

        MagicStorageConfig loaded = MagicStorageConfigManager.loadFrom(configPath);
        assertEquals(12, loaded.radius);
        assertFalse(loaded.enableCopperChests);
        assertFalse(loaded.enableBarrels);
        assertFalse(loaded.enableShulkerBoxes);
    }

    @Test
    void malformedJsonFallsBackToDefaults(@TempDir Path tempDir) throws Exception {
        Path configPath = tempDir.resolve("magic_storage.json");
        Files.writeString(configPath, "{ not valid json !!!", StandardCharsets.UTF_8);

        MagicStorageConfig loaded = MagicStorageConfigManager.loadFrom(configPath);
        assertEquals(MagicStorageConfig.defaults(), loaded);
    }

    @Test
    void outOfBoundsJsonGetsSanitizedAndRewritten(@TempDir Path tempDir) throws Exception {
        Path configPath = tempDir.resolve("magic_storage.json");
        Files.writeString(
            configPath,
            "{\"radius\": 500, \"excludeHotbar\": true, \"highlightEnabled\": true, \"highlightColorRgb\": 16766287, \"playFeedbackSound\": true}",
            StandardCharsets.UTF_8
        );

        MagicStorageConfig loaded = MagicStorageConfigManager.loadFrom(configPath);
        assertEquals(MagicStorageConfig.MAX_RADIUS, loaded.radius);
    }
}
