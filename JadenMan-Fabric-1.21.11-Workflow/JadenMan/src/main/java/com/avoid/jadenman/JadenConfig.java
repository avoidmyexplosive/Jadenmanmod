package com.avoid.jadenman;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JadenConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("jadenman.json");
    public static boolean enabled = true;

    private JadenConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            ConfigData data = GSON.fromJson(Files.readString(FILE), ConfigData.class);
            if (data != null) enabled = data.enabled;
        } catch (Exception exception) {
            System.err.println("[Jaden Man] Could not read config: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(new ConfigData(enabled)));
        } catch (IOException exception) {
            System.err.println("[Jaden Man] Could not save config: " + exception.getMessage());
        }
    }

    private static final class ConfigData {
        boolean enabled = true;
        ConfigData(boolean enabled) { this.enabled = enabled; }
    }
}
