package com.magicstorage.config;

import java.util.Objects;

/**
 * Live-reloadable configuration POJO persisted to {@code config/magic_storage.json}.
 */
public final class MagicStorageConfig {
    public static final int MIN_RADIUS = 1;
    public static final int MAX_RADIUS = 32;
    public static final int DEFAULT_RADIUS = 10;

    public static final boolean DEFAULT_EXCLUDE_HOTBAR = true;
    public static final boolean DEFAULT_HIGHLIGHT_ENABLED = true;
    public static final int DEFAULT_HIGHLIGHT_COLOR_RGB = 0xFFD54F;
    public static final boolean DEFAULT_PLAY_FEEDBACK_SOUND = true;

    public static final boolean DEFAULT_ENABLE_COPPER_CHESTS = false;
    public static final boolean DEFAULT_ENABLE_BARRELS = false;
    public static final boolean DEFAULT_ENABLE_SHULKER_BOXES = false;

    public int radius;
    public boolean excludeHotbar;
    public boolean highlightEnabled;
    public int highlightColorRgb;
    public boolean playFeedbackSound;

    public boolean enableCopperChests;
    public boolean enableBarrels;
    public boolean enableShulkerBoxes;

    public MagicStorageConfig() {
        this.radius = DEFAULT_RADIUS;
        this.excludeHotbar = DEFAULT_EXCLUDE_HOTBAR;
        this.highlightEnabled = DEFAULT_HIGHLIGHT_ENABLED;
        this.highlightColorRgb = DEFAULT_HIGHLIGHT_COLOR_RGB;
        this.playFeedbackSound = DEFAULT_PLAY_FEEDBACK_SOUND;
        this.enableCopperChests = DEFAULT_ENABLE_COPPER_CHESTS;
        this.enableBarrels = DEFAULT_ENABLE_BARRELS;
        this.enableShulkerBoxes = DEFAULT_ENABLE_SHULKER_BOXES;
    }

    public MagicStorageConfig(
        int radius,
        boolean excludeHotbar,
        boolean highlightEnabled,
        int highlightColorRgb,
        boolean playFeedbackSound
    ) {
        this(
            radius,
            excludeHotbar,
            highlightEnabled,
            highlightColorRgb,
            playFeedbackSound,
            DEFAULT_ENABLE_COPPER_CHESTS,
            DEFAULT_ENABLE_BARRELS,
            DEFAULT_ENABLE_SHULKER_BOXES
        );
    }

    public MagicStorageConfig(
        int radius,
        boolean excludeHotbar,
        boolean highlightEnabled,
        int highlightColorRgb,
        boolean playFeedbackSound,
        boolean enableCopperChests,
        boolean enableBarrels,
        boolean enableShulkerBoxes
    ) {
        this.radius = radius;
        this.excludeHotbar = excludeHotbar;
        this.highlightEnabled = highlightEnabled;
        this.highlightColorRgb = highlightColorRgb;
        this.playFeedbackSound = playFeedbackSound;
        this.enableCopperChests = enableCopperChests;
        this.enableBarrels = enableBarrels;
        this.enableShulkerBoxes = enableShulkerBoxes;
        sanitize();
    }

    public static MagicStorageConfig defaults() {
        return new MagicStorageConfig();
    }

    public MagicStorageConfig copy() {
        return new MagicStorageConfig(
            this.radius,
            this.excludeHotbar,
            this.highlightEnabled,
            this.highlightColorRgb,
            this.playFeedbackSound,
            this.enableCopperChests,
            this.enableBarrels,
            this.enableShulkerBoxes
        );
    }

    /**
     * Clamps numeric bounds and masks highlight color to a valid 24-bit RGB value.
     */
    public MagicStorageConfig sanitize() {
        this.radius = Math.clamp(this.radius, MIN_RADIUS, MAX_RADIUS);
        this.highlightColorRgb = this.highlightColorRgb & 0xFFFFFF;
        return this;
    }

    public String formatHighlightColorHex() {
        return String.format("%06X", this.highlightColorRgb & 0xFFFFFF);
    }

    public static Integer parseHexRgb(String raw) {
        if (raw == null) {
            return null;
        }
        String cleaned = raw.trim();
        if (cleaned.startsWith("#")) {
            cleaned = cleaned.substring(1);
        } else if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
            cleaned = cleaned.substring(2);
        }
        if (cleaned.length() != 6) {
            return null;
        }
        try {
            return Integer.parseInt(cleaned, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MagicStorageConfig that)) return false;
        return radius == that.radius
            && excludeHotbar == that.excludeHotbar
            && highlightEnabled == that.highlightEnabled
            && highlightColorRgb == that.highlightColorRgb
            && playFeedbackSound == that.playFeedbackSound
            && enableCopperChests == that.enableCopperChests
            && enableBarrels == that.enableBarrels
            && enableShulkerBoxes == that.enableShulkerBoxes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            radius,
            excludeHotbar,
            highlightEnabled,
            highlightColorRgb,
            playFeedbackSound,
            enableCopperChests,
            enableBarrels,
            enableShulkerBoxes
        );
    }

    @Override
    public String toString() {
        return "MagicStorageConfig{"
            + "radius=" + radius
            + ", excludeHotbar=" + excludeHotbar
            + ", highlightEnabled=" + highlightEnabled
            + ", highlightColorRgb=#" + formatHighlightColorHex()
            + ", playFeedbackSound=" + playFeedbackSound
            + ", enableCopperChests=" + enableCopperChests
            + ", enableBarrels=" + enableBarrels
            + ", enableShulkerBoxes=" + enableShulkerBoxes
            + '}';
    }
}
