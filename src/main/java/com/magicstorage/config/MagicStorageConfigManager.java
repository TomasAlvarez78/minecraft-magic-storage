package com.magicstorage.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Manages live zero-restart loading, sanitization, and atomic persistence of {@link MagicStorageConfig}.
 */
public final class MagicStorageConfigManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("magic_storage");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static final String FILE_NAME = "magic_storage.json";

    private static volatile MagicStorageConfig current = MagicStorageConfig.defaults();

    private MagicStorageConfigManager() {
    }

    public static Path getDefaultConfigPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    public static MagicStorageConfig get() {
        return current;
    }

    public static void setInMemory(MagicStorageConfig config) {
        current = Objects.requireNonNull(config, "config").copy().sanitize();
    }

    public static MagicStorageConfig load() {
        MagicStorageConfig loaded = loadFrom(getDefaultConfigPath());
        current = loaded;
        return loaded;
    }

    public static MagicStorageConfig loadFrom(Path path) {
        if (!Files.exists(path)) {
            MagicStorageConfig defaults = MagicStorageConfig.defaults();
            saveTo(path, defaults);
            return defaults;
        }
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            MagicStorageConfig parsed = GSON.fromJson(reader, MagicStorageConfig.class);
            if (parsed == null) {
                LOGGER.warn("Config file {} was empty; restoring defaults.", path);
                MagicStorageConfig defaults = MagicStorageConfig.defaults();
                saveTo(path, defaults);
                return defaults;
            }
            MagicStorageConfig before = new MagicStorageConfig();
            before.radius = parsed.radius;
            before.excludeHotbar = parsed.excludeHotbar;
            before.highlightEnabled = parsed.highlightEnabled;
            before.highlightColorRgb = parsed.highlightColorRgb;
            before.playFeedbackSound = parsed.playFeedbackSound;
            before.enableCopperChests = parsed.enableCopperChests;
            before.enableBarrels = parsed.enableBarrels;
            before.enableShulkerBoxes = parsed.enableShulkerBoxes;
            parsed.sanitize();
            if (!parsed.equals(before)) {
                saveTo(path, parsed);
            }
            return parsed;
        } catch (IOException | JsonParseException ex) {
            LOGGER.warn("Failed to read config {}; falling back to defaults.", path, ex);
            MagicStorageConfig defaults = MagicStorageConfig.defaults();
            saveTo(path, defaults);
            return defaults;
        }
    }

    public static void updateAndSave(MagicStorageConfig updated) {
        MagicStorageConfig sanitized = Objects.requireNonNull(updated, "updated").copy().sanitize();
        current = sanitized;
        saveTo(getDefaultConfigPath(), sanitized);
    }

    public static void saveTo(Path path, MagicStorageConfig config) {
        MagicStorageConfig sanitized = Objects.requireNonNull(config, "config").copy().sanitize();
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tempFile = path.resolveSibling(path.getFileName().toString() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                GSON.toJson(sanitized, writer);
            }
            Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicEx) {
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(sanitized, writer);
            } catch (IOException fallbackEx) {
                LOGGER.error("Failed to persist Magic Storage config to {}", path, fallbackEx);
            }
        }
    }
}
