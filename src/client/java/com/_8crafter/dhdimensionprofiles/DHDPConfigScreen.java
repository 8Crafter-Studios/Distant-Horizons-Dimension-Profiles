package com._8crafter.dhdimensionprofiles;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.OptionInstance;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;

// import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
// import org.lwjgl.PointerBuffer;
// import org.lwjgl.system.MemoryStack;
// import org.lwjgl.util.nfd.NFDFilterItem;
// import org.lwjgl.util.nfd.NativeFileDialog;
import com._8crafter.dhdimensionprofiles.DHDPState.DimensionSettings;
import com.mojang.serialization.Codec;

public class DHDPConfigScreen extends OptionsSubScreen {

    public DHDPConfigScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("dhdimensionprofiles.options"));
    }

    @Override
    protected void addOptions() {
        if (this.list == null)
            return;

        for (Object entry : asOptions()) {
            if (entry instanceof OptionInstance<?> opt) {
                this.list.addBig(opt);
            } else if (entry instanceof AbstractWidget widget) {
                this.list.addSmall(widget, null);
            }
        }
    }

    @Override
    protected void addFooter() {
        GridLayout grid = new GridLayout();
        grid.defaultCellSetting().padding(4, 2, 4, 2);

        GridLayout.RowHelper row = grid.createRowHelper(3);

        row.addChild(Button.builder(Component.literal("Reset"), b -> {
            DHDPState.resetToDefaults();
            DHDPState.save();
            this.minecraft.setScreen(new DHDPConfigScreen(this.lastScreen));
        }).width(200).build(), 3);

        row.addChild(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose())
                .width(200)
                .build(), 3);

        grid.arrangeElements();

        this.layout.addToFooter(grid, (pos) -> {
        });
        this.layout.setFooterHeight(grid.getHeight() + 13);
        this.repositionElements();
    }

    // private void openImportPicker() {
    // try (MemoryStack stack = MemoryStack.stackPush()) {

    // PointerBuffer outPath = stack.mallocPointer(1);

    // NFDFilterItem.Buffer filters = NFDFilterItem.malloc(1, stack)
    // .name(stack.UTF8("JSON Files"))
    // .spec(stack.UTF8("json"));

    // int result = NativeFileDialog.NFD_OpenDialog(
    // outPath,
    // filters,
    // (CharSequence) null
    // );

    // if (result == NativeFileDialog.NFD_OKAY) {
    // String path = outPath.getStringUTF8(0);
    // DHDPState.importConfigFrom(new File(path));
    // this.client.setScreen(new DHDPConfigScreen(this.parent));
    // } else if (result == NativeFileDialog.NFD_CANCEL) {
    // System.out.println("[DHDP] Import canceled");
    // } else {
    // System.err.println("[DHDP] NFD Error: " + NativeFileDialog.NFD_GetError());
    // }
    // }
    // }

    // private void openExportPicker() {
    // try (MemoryStack stack = MemoryStack.stackPush()) {

    // PointerBuffer outPath = stack.mallocPointer(1);

    // NFDFilterItem.Buffer filters = NFDFilterItem.malloc(1, stack)
    // .name(stack.UTF8("JSON Files"))
    // .spec(stack.UTF8("json"));

    // int result = NativeFileDialog.NFD_SaveDialog(
    // outPath,
    // filters,
    // null,
    // (CharSequence) null
    // );

    // if (result == NativeFileDialog.NFD_OKAY) {
    // String path = outPath.getStringUTF8(0);
    // DHDPState.exportConfigTo(new File(path));
    // System.out.println("[DHDP] Exported to " + path);
    // } else if (result == NativeFileDialog.NFD_CANCEL) {
    // System.out.println("[DHDP] Export canceled");
    // } else {
    // System.err.println("[DHDP] NFD Error: " + NativeFileDialog.NFD_GetError());
    // }
    // }
    // }

    @Override
    public void removed() {
        DHDPState.save();
    }

    private AbstractWidget makeHeader(String text) {
        return new StringWidget(
                Component.literal(text).withStyle(style -> style.withBold(true)),
                this.font);
    }

    protected List<Object> asOptions() {
        Minecraft client = Minecraft.getInstance();

        Collection<String> dimensionIds = new LinkedHashSet<>();

        if (client.level == null) {
            dimensionIds.add(Level.OVERWORLD.location().toString());
            dimensionIds.add(Level.NETHER.location().toString());
            dimensionIds.add(Level.END.location().toString());

            dimensionIds.addAll(DHDPState.getSavedDimensions().keySet());

        } else {
            dimensionIds.add(Level.OVERWORLD.location().toString());
            dimensionIds.add(Level.NETHER.location().toString());
            dimensionIds.add(Level.END.location().toString());

            client.level.registryAccess()
                    .get(Registries.LEVEL_STEM)
                    .ifPresent(registry -> {
                        for (ResourceKey<LevelStem> key : registry.value().registryKeySet()) {
                            dimensionIds.add(key.location().toString());
                        }
                    });

            dimensionIds.add(client.level.dimension().location().toString());
        }

        List<Object> list = new ArrayList<>();

        list.add(makeHeader("GLOBAL SETTINGS"));

        list.add(OptionInstance.createBoolean(
                "option.dhdimensionprofiles.mod_enabled",
                OptionInstance.cachedConstantTooltip(
                        Component.translatable("option.dhdimensionprofiles.mod_enabled.tooltip")),
                DHDPState.modEnabled,
                v -> DHDPState.modEnabled = v));

        list.add(new OptionInstance<>(
                "option.dhdimensionprofiles.use_player_pos",
                OptionInstance.cachedConstantTooltip(
                        Component.translatable("option.dhdimensionprofiles.use_player_pos.tooltip")),
                (t, v) -> Component.literal("" + v),
                new OptionInstance.Enum<>(
                        List.of(DHDPState.PositionSource.values()),
                        Codec.STRING.xmap(DHDPState.PositionSource::valueOf, DHDPState.PositionSource::name)),
                DHDPState.positionSource,
                v -> DHDPState.positionSource = v));

        list.add(new OptionInstance<>(
                "option.dhdimensionprofiles.mode.global",
                OptionInstance.cachedConstantTooltip(
                        Component.translatable("option.dhdimensionprofiles.mode.global.tooltip")),
                (t, v) -> Component.literal("" + v),
                new OptionInstance.Enum<>(
                        List.of(DHDPState.ModeOverride.values()),
                        Codec.STRING.xmap(DHDPState.ModeOverride::valueOf, DHDPState.ModeOverride::name)),
                DHDPState.modeOverride,
                v -> DHDPState.modeOverride = v));

        for (String dimId : dimensionIds) {
            ResourceLocation id = ResourceLocation.parse(dimId);
            ResourceKey<LevelStem> dimKey = ResourceKey.create(Registries.LEVEL_STEM, id);

            DimensionSettings dim = DHDPState.getForDimension(dimKey.location().toString());

            list.add(makeHeader(dimId.toUpperCase()));

            list.add(OptionInstance.createBoolean(
                    "option.dhdimensionprofiles.dim_override",
                    OptionInstance.cachedConstantTooltip(
                            Component.translatable("option.dhdimensionprofiles.dim_override.tooltip")),
                    dim.overridesEnabled,
                    v -> dim.overridesEnabled = v));

            list.add(new OptionInstance<>(
                    "option.dhdimensionprofiles.mode",
                    OptionInstance
                            .cachedConstantTooltip(Component.translatable("option.dhdimensionprofiles.mode.tooltip")),
                    (t, v) -> Component.literal("" + v),
                    new OptionInstance.Enum<>(
                            List.of(DHDPState.Mode.values()),
                            Codec.STRING.xmap(DHDPState.Mode::valueOf, DHDPState.Mode::name)),
                    dim.mode,
                    v -> dim.mode = v));

            list.add(new OptionInstance<>(
                    "option.dhdimensionprofiles.direction",
                    OptionInstance.cachedConstantTooltip(
                            Component.translatable("option.dhdimensionprofiles.direction.tooltip")),
                    (t, v) -> Component.literal("" + v),
                    new OptionInstance.Enum<>(
                            List.of(DimensionSettings.DisableDirection.values()),
                            Codec.STRING.xmap(
                                    DimensionSettings.DisableDirection::valueOf,
                                    DimensionSettings.DisableDirection::name)),
                    dim.direction,
                    v -> dim.direction = v));

            DoubleTextFieldWidget thresholdField = new DoubleTextFieldWidget(
                    this.font,
                    0,
                    120,
                    310,
                    20,
                    Component.literal("Threshold Y"),
                    dim.thresholdY,
                    newValue -> dim.thresholdY = newValue)
                    .setTooltip(Component.translatable("option.dhdimensionprofiles.threshold_y.tooltip"))
                    .setMin(Double.MIN_VALUE)
                    .setMax(Double.MAX_VALUE);

            list.add(thresholdField);
        }

        return list;
    }
}
