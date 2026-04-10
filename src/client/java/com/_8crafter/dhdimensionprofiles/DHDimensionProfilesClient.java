package com._8crafter.dhdimensionprofiles;

import com._8crafter.dhdimensionprofiles.DHDPState.ComputedDHShouldBeEnabledStatus;
import com._8crafter.dhdimensionprofiles.DHDPState.DimensionSettings;
import com._8crafter.dhdimensionprofiles.DHDPState.DimensionSettings.DisableDirection;
import com._8crafter.dhdimensionprofiles.DHDPState.Mode;
import com._8crafter.dhdimensionprofiles.DHDPState.ModeOverride;
import com._8crafter.dhdimensionprofiles.DHDPState.PositionSource;
import com.seibel.distanthorizons.api.DhApi;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import org.lwjgl.glfw.GLFW;

public class DHDimensionProfilesClient implements ClientModInitializer {

    private static KeyMapping toggleMod;
    private static KeyMapping togglePosSource;
    private static KeyMapping cycleMode_global;
    private static KeyMapping forceOn_global;
    private static KeyMapping forceOff_global;
    private static KeyMapping forceToggle_global;
    private static KeyMapping modeForceOn_global;
    private static KeyMapping modeForceOff_global;
    private static KeyMapping modeAuto_global;

    private static KeyMapping cycleMode;
    private static KeyMapping forceOn;
    private static KeyMapping forceOff;
    private static KeyMapping forceToggle;
    private static KeyMapping modeForceOn;
    private static KeyMapping modeForceOff;
    private static KeyMapping modeAuto;
    private static KeyMapping incY;
    private static KeyMapping decY;
    private static KeyMapping toggleDimOverride;
    private static KeyMapping toggleDirection;

    private ComputedDHShouldBeEnabledStatus lastAppliedEnabled = ComputedDHShouldBeEnabledStatus.NA;

    @Override
    public void onInitializeClient() {
        DHDPState.load();
        DHDPDebugEntries.register();

        KeyMapping.Category category = KeyMapping.Category
                .register(ResourceLocation.fromNamespaceAndPath("dhdimensionprofiles", "dhdimensionprofiles"));

        toggleMod = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.toggle_mod", GLFW.GLFW_KEY_UNKNOWN, category));

        togglePosSource = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.toggle_pos_source", GLFW.GLFW_KEY_UNKNOWN, category));
        cycleMode_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.cycle_mode.global", GLFW.GLFW_KEY_UNKNOWN, category));

        forceOn_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.force_on.global", GLFW.GLFW_KEY_UNKNOWN, category));

        forceOff_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.force_off.global", GLFW.GLFW_KEY_UNKNOWN, category));

        forceToggle_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.force_toggle.global", GLFW.GLFW_KEY_UNKNOWN, category));

        modeForceOn_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.mode_force_on.global", GLFW.GLFW_KEY_UNKNOWN, category));

        modeForceOff_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.mode_force_off.global", GLFW.GLFW_KEY_UNKNOWN, category));

        modeAuto_global = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.mode_auto.global", GLFW.GLFW_KEY_UNKNOWN, category));

        cycleMode = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.cycle_mode", GLFW.GLFW_KEY_UNKNOWN, category));

        forceOn = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.force_on", GLFW.GLFW_KEY_UNKNOWN, category));

        forceOff = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.force_off", GLFW.GLFW_KEY_UNKNOWN, category));

        forceToggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.force_toggle", GLFW.GLFW_KEY_UNKNOWN, category));

        modeForceOn = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.mode_force_on", GLFW.GLFW_KEY_UNKNOWN, category));

        modeForceOff = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.mode_force_off", GLFW.GLFW_KEY_UNKNOWN, category));

        modeAuto = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.mode_auto", GLFW.GLFW_KEY_UNKNOWN, category));

        incY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.inc_y", GLFW.GLFW_KEY_UNKNOWN, category));

        decY = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.dec_y", GLFW.GLFW_KEY_UNKNOWN, category));

        toggleDimOverride = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.toggle_dim_override", GLFW.GLFW_KEY_UNKNOWN, category));

        toggleDirection = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.dhdimensionprofiles.toggle_direction", GLFW.GLFW_KEY_UNKNOWN, category));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(Minecraft client) {
        if (client.player == null || client.level == null)
            return;

        handleKeybinds(client);
        applyDhLogic(client);
    }

    private void handleKeybinds(Minecraft client) {

        while (toggleMod.consumeClick()) {
            DHDPState.modEnabled = !DHDPState.modEnabled;
            DHDPState.markDirty();
            send(client, "DHDP: Mod " + (DHDPState.modEnabled ? "ENABLED" : "DISABLED"));
        }

        while (togglePosSource.consumeClick()) {
            DHDPState.positionSource = switch (DHDPState.positionSource) {
                case PLAYER -> PositionSource.CAMERA;
                case CAMERA -> PositionSource.PLAYER;
            };
            DHDPState.markDirty();
            send(client, "DHDP: Using " +
                    (DHDPState.positionSource == PositionSource.PLAYER ? "PLAYER position" : "CAMERA position"));
        }

        while (cycleMode_global.consumeClick()) {
            DHDPState.modeOverride = switch (DHDPState.modeOverride) {
                case NONE -> ModeOverride.FORCE_ON;
                case FORCE_ON -> ModeOverride.FORCE_OFF;
                case FORCE_OFF -> ModeOverride.NONE;
            };
            DHDPState.markDirty();
            send(client, "DHDP: Mode override " + DHDPState.modeOverride + " (this dimension)");
        }

        while (forceOn_global.consumeClick()) {
            if (DHDPState.modeOverride == ModeOverride.FORCE_ON) {
                DHDPState.modeOverride = ModeOverride.NONE;
                DHDPState.markDirty();
                send(client, "DHDP: Mode override NONE (this dimension)");
            } else {
                DHDPState.modeOverride = ModeOverride.FORCE_ON;
                DHDPState.markDirty();
                send(client, "DHDP: Mode override FORCE_ON (this dimension)");
            }
        }

        while (forceOff_global.consumeClick()) {
            if (DHDPState.modeOverride == ModeOverride.FORCE_OFF) {
                DHDPState.modeOverride = ModeOverride.NONE;
                DHDPState.markDirty();
                send(client, "DHDP: Mode override NONE (this dimension)");
            } else {
                DHDPState.modeOverride = ModeOverride.FORCE_OFF;
                DHDPState.markDirty();
                send(client, "DHDP: Mode override FORCE_OFF (this dimension)");
            }
        }

        while (forceToggle_global.consumeClick()) {
            if (DHDPState.modeOverride == ModeOverride.FORCE_ON) {
                DHDPState.modeOverride = ModeOverride.FORCE_OFF;
                DHDPState.markDirty();
                send(client, "DHDP: Mode override FORCE_OFF (this dimension)");
            } else {
                DHDPState.modeOverride = ModeOverride.FORCE_ON;
                DHDPState.markDirty();
                send(client, "DHDP: Mode override FORCE_ON (this dimension)");
            }
        }

        while (modeForceOn_global.consumeClick()) {
            DHDPState.modeOverride = ModeOverride.FORCE_ON;
            DHDPState.markDirty();
            send(client, "DHDP: Mode override FORCE_ON (this dimension)");
        }

        while (modeForceOff_global.consumeClick()) {
            DHDPState.modeOverride = ModeOverride.FORCE_OFF;
            DHDPState.markDirty();
            send(client, "DHDP: Mode override FORCE_OFF (this dimension)");
        }

        while (modeAuto_global.consumeClick()) {
            DHDPState.modeOverride = ModeOverride.NONE;
            DHDPState.markDirty();
            send(client, "DHDP: Mode override NONE (this dimension)");
        }

        DimensionSettings dim = DHDPState.getForCurrentDimension(client);

        while (cycleMode.consumeClick()) {
            dim.mode = switch (dim.mode) {
                case AUTO -> Mode.FORCE_ON;
                case FORCE_ON -> Mode.FORCE_OFF;
                case FORCE_OFF -> Mode.AUTO;
            };
            DHDPState.markDirty();
            send(client, "DHDP: Mode " + dim.mode + " (this dimension)");
        }

        while (forceOn.consumeClick()) {
            if (dim.mode == Mode.FORCE_ON) {
                dim.mode = Mode.AUTO;
                DHDPState.markDirty();
                send(client, "DHDP: Mode AUTO (this dimension)");
            } else {
                dim.mode = Mode.FORCE_ON;
                DHDPState.markDirty();
                send(client, "DHDP: Mode FORCE_ON (this dimension)");
            }
        }

        while (forceOff.consumeClick()) {
            if (dim.mode == Mode.FORCE_OFF) {
                dim.mode = Mode.AUTO;
                DHDPState.markDirty();
                send(client, "DHDP: Mode AUTO (this dimension)");
            } else {
                dim.mode = Mode.FORCE_OFF;
                DHDPState.markDirty();
                send(client, "DHDP: Mode FORCE_OFF (this dimension)");
            }
        }

        while (forceToggle.consumeClick()) {
            if (dim.mode == Mode.FORCE_ON) {
                dim.mode = Mode.FORCE_OFF;
                DHDPState.markDirty();
                send(client, "DHDP: Mode FORCE_OFF (this dimension)");
            } else {
                dim.mode = Mode.FORCE_ON;
                DHDPState.markDirty();
                send(client, "DHDP: Mode FORCE_ON (this dimension)");
            }
        }

        while (modeForceOn.consumeClick()) {
            dim.mode = Mode.FORCE_ON;
            DHDPState.markDirty();
            send(client, "DHDP: Mode FORCE_ON (this dimension)");
        }

        while (modeForceOff.consumeClick()) {
            dim.mode = Mode.FORCE_OFF;
            DHDPState.markDirty();
            send(client, "DHDP: Mode FORCE_OFF (this dimension)");
        }

        while (modeAuto.consumeClick()) {
            dim.mode = Mode.AUTO;
            DHDPState.markDirty();
            send(client, "DHDP: Mode AUTO (this dimension)");
        }

        while (incY.consumeClick()) {
            dim.thresholdY += 1.0;
            DHDPState.markDirty();
            send(client, "DHDP: Threshold Y = " + dim.thresholdY + " (this dimension)");
        }

        while (decY.consumeClick()) {
            dim.thresholdY -= 1.0;
            DHDPState.markDirty();
            send(client, "DHDP: Threshold Y = " + dim.thresholdY + " (this dimension)");
        }

        while (toggleDimOverride.consumeClick()) {
            dim.overridesEnabled = !dim.overridesEnabled;
            DHDPState.markDirty();
            send(client, "DHDP: Overrides " +
                    (dim.overridesEnabled ? "ENABLED" : "DISABLED") + " (this dimension)");
        }

        while (toggleDirection.consumeClick()) {
            dim.direction = (dim.direction == DisableDirection.BELOW)
                    ? DisableDirection.ABOVE
                    : DisableDirection.BELOW;
            DHDPState.markDirty();

            send(client, "DHDP: Disable direction = " + dim.direction + " (this dimension)");
        }
    }

    private void applyDhLogic(Minecraft client) {
        var api = DhApi.Delayed.configs;
        if (api == null)
            return;

        var graphics = api.graphics();
        if (graphics == null)
            return;

        DHDPState.ComputedDHShouldBeEnabledStatus shouldEnable = DHDPState.computeDhShouldBeEnabled(client);

        if (shouldEnable != lastAppliedEnabled) {
            if (shouldEnable == DHDPState.ComputedDHShouldBeEnabledStatus.NA) {
                graphics.renderingMode().setValue(null);
            } else {
                graphics.renderingEnabled().setValue(shouldEnable == DHDPState.ComputedDHShouldBeEnabledStatus.ENABLED);
            }
            lastAppliedEnabled = shouldEnable;
        }
    }

    private void send(Minecraft client, String msg) {
        if (client.player != null) {
            client.player.displayClientMessage(Component.literal(msg), true);
        }
    }
}
