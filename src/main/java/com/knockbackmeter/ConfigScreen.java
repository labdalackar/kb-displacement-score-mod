package com.knockbackmeter;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Plain vanilla config screen (no Cloth Config needed), opened from Mod Menu. */
public class ConfigScreen extends Screen {
    private final Screen parent;

    public ConfigScreen(Screen parent) {
        super(Component.literal("Knockback Meter"));
        this.parent = parent;
    }

    private static Component onOff(String label, boolean value) {
        return Component.literal(label + ": " + (value ? "ON" : "OFF"));
    }

    @Override
    protected void init() {
        KnockbackConfig cfg = KnockbackConfig.get();
        int w = 220;
        int x = this.width / 2 - w / 2;
        int y = this.height / 6;
        int step = 24;

        addRenderableWidget(Button.builder(onOff("Enabled", cfg.enabled), b -> {
            cfg.enabled = !cfg.enabled;
            b.setMessage(onOff("Enabled", cfg.enabled));
            KnockbackConfig.save();
        }).bounds(x, y, w, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Output: " + (cfg.showInChat ? "Chat" : "Action bar")), b -> {
                    cfg.showInChat = !cfg.showInChat;
                    b.setMessage(Component.literal("Output: " + (cfg.showInChat ? "Chat" : "Action bar")));
                    KnockbackConfig.save();
                }).bounds(x, y + step, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Decimals: " + cfg.decimals), b -> {
            cfg.decimals = cfg.decimals % 3 + 1;
            b.setMessage(Component.literal("Decimals: " + cfg.decimals));
            KnockbackConfig.save();
        }).bounds(x, y + step * 2, w, 20).build());

        addRenderableWidget(Button.builder(onOff("Show average", cfg.showAverage), b -> {
            cfg.showAverage = !cfg.showAverage;
            b.setMessage(onOff("Show average", cfg.showAverage));
            KnockbackConfig.save();
        }).bounds(x, y + step * 3, w, 20).build());

        addRenderableWidget(new SamplesSlider(x, y + step * 4, w, 20, cfg));

        addRenderableWidget(Button.builder(onOff("Show angle (degrees)", cfg.showAngle), b -> {
            cfg.showAngle = !cfg.showAngle;
            b.setMessage(onOff("Show angle (degrees)", cfg.showAngle));
            KnockbackConfig.save();
        }).bounds(x, y + step * 5, w, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Reset average"),
                b -> KnockbackTracker.clearAverage()).bounds(x, y + step * 6, w, 20).build());

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(x, y + step * 7 + 8, w, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        KnockbackConfig.save();
        this.minecraft.setScreen(parent);
    }

    private static final class SamplesSlider extends AbstractSliderButton {
        private final KnockbackConfig cfg;

        SamplesSlider(int x, int y, int w, int h, KnockbackConfig cfg) {
            super(x, y, w, h, Component.empty(), (cfg.averageSamples - 2) / 48.0);
            this.cfg = cfg;
            updateMessage();
        }

        private int samples() {
            return 2 + (int) Math.round(this.value * 48.0);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal("Average over last " + samples() + " hits"));
        }

        @Override
        protected void applyValue() {
            cfg.averageSamples = samples();
            KnockbackConfig.save();
        }
    }
}
