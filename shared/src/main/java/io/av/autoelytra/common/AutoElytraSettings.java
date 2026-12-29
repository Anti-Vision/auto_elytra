package io.av.autoelytra.common;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;

public final class AutoElytraSettings {
    private static final String ENABLED_KEY = "enabled";
    private static final String FILE_NAME = "autoelytra.properties";

    private AutoElytraSettings() {}

    public static boolean load(Minecraft minecraft, boolean defaultValue) {
        Path file = getConfigFile(minecraft);
        if (!Files.isRegularFile(file)) {
            return defaultValue;
        }

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
            return Boolean.parseBoolean(
                    properties.getProperty(ENABLED_KEY, Boolean.toString(defaultValue)));
        } catch (IOException exception) {
            return defaultValue;
        }
    }

    public static void save(Minecraft minecraft, boolean enabled) {
        Path file = getConfigFile(minecraft);
        Properties properties = new Properties();
        properties.setProperty(ENABLED_KEY, Boolean.toString(enabled));

        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                properties.store(output, "Auto Elytra client settings");
            }
        } catch (IOException exception) {
            // Keep the game running if the setting cannot be written.
        }
    }

    private static Path getConfigFile(Minecraft minecraft) {
        return minecraft.gameDirectory.toPath()
                .resolve("config")
                .resolve(FILE_NAME);
    }
}
