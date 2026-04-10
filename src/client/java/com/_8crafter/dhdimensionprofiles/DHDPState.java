package com._8crafter.dhdimensionprofiles;

import com.google.gson.*;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class DHDPState {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir()
            .resolve("dhdimensionprofiles.json");

    public enum Mode {
        AUTO,
        FORCE_ON,
        FORCE_OFF
    }

    public enum ModeOverride {
        NONE,
        FORCE_ON,
        FORCE_OFF
    }

    public enum PositionSource {
        PLAYER,
        CAMERA
    }

    public static boolean modEnabled = true;
    public static PositionSource positionSource = PositionSource.PLAYER;
    public static ModeOverride modeOverride = ModeOverride.NONE;

    public static class DimensionSettings {

        public boolean overridesEnabled = true;
        public Mode mode = Mode.AUTO;
        public double thresholdY = 40.0;
        public DisableDirection direction = DisableDirection.BELOW;

        public enum DisableDirection {
            BELOW,
            ABOVE
        }
    }

    private static final Map<String, DimensionSettings> PER_DIM = new HashMap<>();

    public static DimensionSettings getForCurrentDimension(Minecraft client) {
        if (client.level == null) {
            return getForDimension("minecraft:overworld");
        }
        return getForDimension(client.level.dimension());
    }

    public static DimensionSettings getForDimension(ResourceKey<Level> key) {
        return getForDimension(key.location().toString());
    }

    public static DimensionSettings getForDimension(DimensionType type) {
        return getForDimension(type.toString());
    }

    public static DimensionSettings getForDimension(String key) {
        return PER_DIM.computeIfAbsent(key, k -> new DimensionSettings());
    }

    public static Map<String, DimensionSettings> getSavedDimensions() {
        return PER_DIM;
    }

    public static void resetToDefaults() {
        modEnabled = true;
        positionSource = PositionSource.PLAYER;
        modeOverride = ModeOverride.NONE;

        PER_DIM.clear();
    }

    public static void load() {
        System.out.println("[DHDP] Loading config from: " + CONFIG_PATH.toAbsolutePath());
        if (!Files.exists(CONFIG_PATH)) {
            System.out.println("[DHDP] No config found, creating default.");
            save();
            return;
        }
        System.out.println("[DHDP] Found config at: " + CONFIG_PATH.toAbsolutePath());

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();

            modEnabled = root.has("modEnabled") && root.get("modEnabled").getAsBoolean();
            if (root.has("positionSource"))
                positionSource = PositionSource.valueOf(root.get("positionSource").getAsString());

            PER_DIM.clear();

            if (root.has("dimensions")) {
                JsonObject dims = root.getAsJsonObject("dimensions");

                for (String key : dims.keySet()) {
                    JsonObject obj = dims.getAsJsonObject(key);

                    DimensionSettings ds = new DimensionSettings();

                    if (obj.has("overridesEnabled"))
                        ds.overridesEnabled = obj.get("overridesEnabled").getAsBoolean();

                    if (obj.has("mode"))
                        ds.mode = Mode.valueOf(obj.get("mode").getAsString());

                    if (obj.has("thresholdY"))
                        ds.thresholdY = obj.get("thresholdY").getAsDouble();

                    if (obj.has("direction"))
                        ds.direction = DimensionSettings.DisableDirection.valueOf(obj.get("direction").getAsString());

                    PER_DIM.put(key, ds);
                }
            }

            System.out.println("[DHDP] Loaded config: " + CONFIG_PATH);

        } catch (Exception e) {
            System.err.println("[DHDP] Failed to load config:");
            e.printStackTrace();
        }

    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();

            root.addProperty("modEnabled", modEnabled);
            root.addProperty("positionSource", positionSource.name());

            JsonObject dims = new JsonObject();
            for (Map.Entry<String, DimensionSettings> entry : PER_DIM.entrySet()) {
                DimensionSettings ds = entry.getValue();
                JsonObject obj = new JsonObject();

                obj.addProperty("overridesEnabled", ds.overridesEnabled);
                obj.addProperty("mode", ds.mode.name());
                obj.addProperty("thresholdY", ds.thresholdY);
                obj.addProperty("direction", ds.direction.name());

                dims.add(entry.getKey(), obj);
            }

            root.add("dimensions", dims);

            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(root, writer);
            }

            System.out.println("[DHDP] Saved config.");

        } catch (Exception e) {
            System.err.println("[DHDP] Failed to save config:");
            e.printStackTrace();
        }
    }

    public static void markDirty() {
        save();
    }

    public static void exportConfigTo(File file) {
        Path exportPath = file.toPath();

        try {
            Files.copy(CONFIG_PATH, exportPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[DHDP] Exported config to: " + exportPath.toAbsolutePath());
        } catch (Exception e) {
            System.err.println("[DHDP] Failed to export config:");
            e.printStackTrace();
        }
    }

    public static void importConfigFrom(File file) {
        Path importPath = file.toPath();

        if (!Files.exists(importPath)) {
            System.err.println("[DHDP] No import file found at: " + importPath.toAbsolutePath());
            return;
        }

        try {
            Files.copy(importPath, CONFIG_PATH, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            System.out.println("[DHDP] Imported config from: " + importPath.toAbsolutePath());
            load();
        } catch (Exception e) {
            System.err.println("[DHDP] Failed to import config:");
            e.printStackTrace();
        }
    }

    public static enum ComputedDHShouldBeEnabledStatus {
        NA,
        ENABLED,
        DISABLED
    }

    public static ComputedDHShouldBeEnabledStatus computeDhShouldBeEnabled(Minecraft client) {
        if (client.level == null) {
            return ComputedDHShouldBeEnabledStatus.NA;
        }

        DimensionSettings dim = DHDPState.getForCurrentDimension(client);

        if (!DHDPState.modEnabled || !dim.overridesEnabled) {
            return ComputedDHShouldBeEnabledStatus.NA;
        }

        boolean shouldEnable;

        switch (DHDPState.modeOverride) {
            case NONE -> {
                switch (dim.mode) {
                    case FORCE_ON -> shouldEnable = true;
                    case FORCE_OFF -> shouldEnable = false;
                    case AUTO -> {
                        double y = (DHDPState.positionSource == PositionSource.PLAYER)
                                ? client.player.getY()
                                : client.gameRenderer.getMainCamera().getPosition().y;

                        shouldEnable = (dim.direction == DimensionSettings.DisableDirection.BELOW)
                                ? y > dim.thresholdY
                                : y < dim.thresholdY;
                    }
                    default -> shouldEnable = true;
                }
            }
            case FORCE_ON -> shouldEnable = true;
            case FORCE_OFF -> shouldEnable = false;
            default -> shouldEnable = true;
        }

        return shouldEnable == true ? ComputedDHShouldBeEnabledStatus.ENABLED
                : ComputedDHShouldBeEnabledStatus.DISABLED;
    }
}
