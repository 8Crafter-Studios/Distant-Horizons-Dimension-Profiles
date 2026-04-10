package com._8crafter.dhdimensionprofiles;

import org.jetbrains.annotations.Nullable;

import com._8crafter.dhdimensionprofiles.DHDPState.DimensionSettings;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugEntryCategory;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

public class DHDPDebugEntries {

    public static final DebugEntryCategory CATEGORY = new DebugEntryCategory(
            Component.literal("Distant Horizons Dimension Profiles"), 10.0F);

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("dhdp", path);
    }

    public static void register() {
        DebugScreenEntries.register(id("dhdp_enabled"), new ModEnabledEntry());
        DebugScreenEntries.register(id("dh_active_state"), new DHActiveStateEntry());
        DebugScreenEntries.register(id("position_source"), new PositionSourceEntry());
        DebugScreenEntries.register(id("global_mode"), new GlobalModeEntry());

        DebugScreenEntries.register(id("pos_camera"), new CameraPosEntry());
        DebugScreenEntries.register(id("pos_player"), new PlayerPosEntry());

        DebugScreenEntries.register(id("dim_overrides"), new DimOverridesEntry());
        DebugScreenEntries.register(id("dim_mode"), new DimModeEntry());
        DebugScreenEntries.register(id("dim_direction"), new DimDirectionEntry());
        DebugScreenEntries.register(id("dim_threshold"), new DimThresholdEntry());

    }

    private static abstract class BaseEntry implements DebugScreenEntry {
        @Override
        public DebugEntryCategory category() {
            return CATEGORY;
        }

        @Override
        public boolean isAllowed(boolean reducedDebugInfo) {
            return true;
        }
    }

    private static class ModEnabledEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                    "DHDP Enabled: " + DHDPState.modEnabled);
        }
    }

    private static class PositionSourceEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                    "Position Source: " + DHDPState.positionSource);
        }
    }

    private static class GlobalModeEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                    "Global Mode Override: " + DHDPState.modeOverride);
        }
    }

    private static class CameraPosEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            if (level == null && Minecraft.getInstance().player == null)
                return;
            var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            var pos = cam.getPosition();
            d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                    "Camera Pos: " + pos.x + ", " + pos.y + ", " + pos.z);
        }
    }

    private static class PlayerPosEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            var p = Minecraft.getInstance().player;
            if (p != null) {
                d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                        "Player Pos: " + p.getX() + ", " + p.getY() + ", " + p.getZ());
            }
        }
    }

    private static DimensionSettings dim(Level level) {
        return DHDPState.getForDimension(level.dimension());
    }

    private static class DimOverridesEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            if (level != null) {
                d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                        "Dimension - Overrides Enabled: " + dim(level).overridesEnabled);
            }
        }
    }

    private static class DimModeEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            if (level != null) {
                d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                        "Dimension - Mode: " + dim(level).mode);
            }
        }
    }

    private static class DimDirectionEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            if (level != null) {
                d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                        "Dimension - Disable Direction: " + dim(level).direction);
            }
        }
    }

    private static class DimThresholdEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            if (level != null) {
                d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                        "Dimension - Threshold Y: " + dim(level).thresholdY);
            }
        }
    }

    private static class DHActiveStateEntry extends BaseEntry {
        @Override
        public void display(DebugScreenDisplayer d, @Nullable Level level,
                @Nullable LevelChunk c1, @Nullable LevelChunk c2) {
            DHDPState.ComputedDHShouldBeEnabledStatus active = DHDPState
                    .computeDhShouldBeEnabled(Minecraft.getInstance());
            d.addToGroup(ResourceLocation.fromNamespaceAndPath("dhdp", "debug_info"),
                    "Computed DH Activation State: "
                            + (active == DHDPState.ComputedDHShouldBeEnabledStatus.NA ? "N/A" : active));
        }
    }
}
