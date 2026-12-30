package com.yourname.freecam189;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {

    private static final int WHITE = 0xFFFFFFFF;

    private final Settings settings;

    public SettingsScreen(Settings settings) {
        super(Component.literal("Freecam Settings"));
        this.settings = settings;
    }

    @Override
    protected void init() {
        int left = width / 2 - 110;

        adjuster(0, () -> settings.speed *= 0.8, () -> settings.speed *= 1.25);
        adjuster(1, () -> settings.smoothing -= 0.05, () -> settings.smoothing += 0.05);
        adjuster(2, () -> {
            if (settings.fov > 0) settings.fov = settings.fov <= 10 ? 0 : settings.fov - 5;
        }, () -> settings.fov = settings.fov <= 0 ? 70 : settings.fov + 5);

        toggle(0, "sneak", settings.keepSneak, () -> settings.keepSneak = !settings.keepSneak);
        toggle(1, "walk", settings.keepWalk, () -> settings.keepWalk = !settings.keepWalk);
        toggle(2, "jump", settings.keepJump, () -> settings.keepJump = !settings.keepJump);
        toggle(3, "sprint", settings.keepSprint, () -> settings.keepSprint = !settings.keepSprint);
        toggle(4, "attack", settings.keepAttack, () -> settings.keepAttack = !settings.keepAttack);
        toggle(5, "use", settings.keepUse, () -> settings.keepUse = !settings.keepUse);

        button(left, height / 2 + 68, 220, "Camera tracks me: " + onOff(settings.track),
                () -> settings.track = !settings.track);

        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width / 2 - 50, height / 2 + 92, 100, 20).build());
    }

    private void adjuster(int row, Runnable less, Runnable more) {
        int top = height / 2 - 76 + row * 24;
        button(width / 2 - 110, top, 20, "-", less);
        button(width / 2 + 90, top, 20, "+", more);
    }

    private void toggle(int i, String name, boolean on, Runnable action) {
        button(width / 2 - 110 + (i % 2) * 112, height / 2 + 2 + (i / 2) * 22, 108,
                "Keep " + name + ": " + onOff(on), action);
    }

    private void button(int x, int y, int w, String label, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(label), b -> {
            action.run();
            settings.save();
            rebuildWidgets();
        }).bounds(x, y, w, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int top = height / 2 - 70;
        graphics.centeredText(font, "Freecam Settings", width / 2, top - 26, WHITE);
        graphics.centeredText(font, String.format("Speed: %.1f blocks/s", settings.speed),
                width / 2, top, WHITE);
        graphics.centeredText(font, String.format("Smoothing: %.2f", settings.smoothing),
                width / 2, top + 24, WHITE);
        graphics.centeredText(font,
                settings.fov <= 0 ? "FOV: game default" : String.format("FOV: %.0f", settings.fov),
                width / 2, top + 48, WHITE);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
