package com._8crafter.dhdimensionprofiles;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;
import java.util.function.DoubleConsumer;

public class DoubleTextFieldWidget extends EditBox {

    private final Font font;
    private final DoubleConsumer onValueChanged;
    private final Component label;
    private Tooltip tooltip;

    private Double min = null;
    private Double max = null;

    private boolean valid = true;

    public DoubleTextFieldWidget(Font font,
            int x, int y, int width, int height,
            Component label,
            double initialValue,
            DoubleConsumer onValueChanged) {

        super(font, x, y, width, height, label);
        this.font = font;
        this.label = label;
        this.onValueChanged = onValueChanged;

        this.setValue(Double.toString(initialValue));
        this.normalizeValue();
        this.setResponder(this::onTextChanged);
    }

    public DoubleTextFieldWidget setTooltip(Component text) {
        this.tooltip = Tooltip.create(text);
        return this;
    }

    public DoubleTextFieldWidget setMin(Double min) {
        this.min = min;
        return this;
    }

    public DoubleTextFieldWidget setMax(Double max) {
        this.max = max;
        return this;
    }

    private void onTextChanged(String text) {
        try {
            double value = Double.parseDouble(text.trim());

            if (min != null && value < min)
                value = min;
            if (max != null && value > max)
                value = max;

            valid = true;
            onValueChanged.accept(value);

        } catch (NumberFormatException e) {
            valid = false;
        }
    }

    @Override
    public void setFocused(boolean focused) {
        boolean wasFocused = this.isFocused();
        super.setFocused(focused);

        if (wasFocused && !focused) {
            normalizeValue();
        }
    }

    private void normalizeValue() {
        String text = this.getValue().trim();

        try {
            double value = Double.parseDouble(text);

            if (min != null && value < min)
                value = min;
            if (max != null && value > max)
                value = max;

            String normalized = (value == (long) value)
                    ? Long.toString((long) value)
                    : Double.toString(value);

            this.setValue(normalized);
            this.valid = true;
            onValueChanged.accept(value);

        } catch (NumberFormatException e) {
            this.setValue("");
            this.valid = false;
        }
    }

    @Override
    public void renderWidget(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        if (!valid) {
            gfx.fill(
                    this.getX() - 1,
                    this.getY() - 1,
                    this.getX() + this.getWidth() + 1,
                    this.getY() + this.getHeight() + 1,
                    0x80FF0000);
        }

        String realText = this.getValue();
        if (!this.isFocused()) {
            this.setValue("");
        }

        super.renderWidget(gfx, mouseX, mouseY, delta);

        if (!this.isFocused()) {
            this.setValue(realText);

            String combined = this.label.getString() + ": " + realText;

            gfx.drawString(
                    this.font,
                    combined,
                    this.getX() + 4,
                    this.getY() + (this.getHeight() - 8) / 2,
                    0xFFFFFFFF);
        }

        if (tooltip != null && this.isHovered()) {
            Minecraft mc = Minecraft.getInstance();
            List<FormattedCharSequence> lines = tooltip.toCharSequence(mc);
            gfx.setTooltipForNextFrame(
                    this.font,
                    lines,
                    mouseX,
                    mouseY);
        }
    }
}
