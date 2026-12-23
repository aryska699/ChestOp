package com.pvptrainer.ui;

import com.pvptrainer.config.VisualConfig;
import com.pvptrainer.input.VisualKeyBinds;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

public final class VisualScreen extends Screen {
    private final VisualConfig config;

    public VisualScreen(VisualConfig config) {
        super(Text.literal("Visual Scanner"));
        this.config = config;
    }

    @Override
    protected void init() {
        clearChildren();
        int w = 240;
        int x = (this.width - w) / 2;
        int y = (this.height - 200) / 2;

        addDrawableChild(toggle(x, y, w, "Scanner", config.enabled, v -> config.enabled = v));
        y += 24;
        addDrawableChild(slider(x, y, w, "Range", 16.0, 128.0, config.range, v -> config.range = (int) v));
        y += 24;
        addDrawableChild(toggle(x, y, w, "Chests", config.scanChests, v -> config.scanChests = v));
        y += 24;
        addDrawableChild(toggle(x, y, w, "Shulkers", config.scanShulkers, v -> config.scanShulkers = v));
        y += 24;
        addDrawableChild(toggle(x, y, w, "Trapped", config.scanTrappedChests, v -> config.scanTrappedChests = v));
        y += 24;
        addDrawableChild(toggle(x, y, w, "Barrels", config.scanBarrels, v -> config.scanBarrels = v));
        y += 24;
        addDrawableChild(toggle(x, y, w, "Ender Chests", config.scanEnderChests, v -> config.scanEnderChests = v));
        y += 24;
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Bind: " + VisualKeyBinds.getKeyName(config.bindKey)),
                b -> {}
        ).dimensions(x, y, w, 20).build());
    }

    private ButtonWidget toggle(int x, int y, int w, String label, boolean init, Consumer<Boolean> setter) {
        final boolean[] s = {init};
        return ButtonWidget.builder(Text.literal(label + ": " + (s[0] ? "ON" : "OFF")), b -> {
            s[0] = !s[0];
            setter.accept(s[0]);
            config.save();
            b.setMessage(Text.literal(label + ": " + (s[0] ? "ON" : "OFF")));
        }).dimensions(x, y, w, 20).build();
    }

    private SliderWidget slider(int x, int y, int w, String label, double min, double max, double cur, DoubleConsumer setter) {
        double norm = Math.max(0.0, Math.min(1.0, (cur - min) / (max - min)));
        return new SliderWidget(x, y, w, 20, Text.literal(label + ": " + String.format("%.0f", cur)), norm) {
            @Override
            protected void updateMessage() {
                setMessage(Text.literal(label + ": " + String.format("%.0f", min + value * (max - min))));
            }

            @Override
            protected void applyValue() {
                setter.accept(min + value * (max - min));
                config.save();
            }
        };
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x88000000);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
} 
