package vao.somethings.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import vao.somethings.SomethingsMonstery;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(SomethingsMonstery.MOD_ID + ".json");

    private static ModConfig config = new ModConfig();

    private ConfigManager() {
    }

    public static ModConfig get() {
        return config;
    }

    public static void set(ModConfig newConfig) {
        config = newConfig != null ? newConfig : new ModConfig();
        config.rebuildCaches();
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    config = loaded;
                } else {
                    config = new ModConfig();
                }
            } catch (Exception e) {
                SomethingsMonstery.LOGGER.error("Failed to load config from {}, using defaults", CONFIG_PATH, e);
                config = new ModConfig();
            }
        } else {
            config = new ModConfig();
        }
        config.rebuildCaches();
        save();
    }

    public static void save() {
        config.rebuildCaches();
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            SomethingsMonstery.LOGGER.error("Failed to save config to {}", CONFIG_PATH, e);
        }
    }
}
