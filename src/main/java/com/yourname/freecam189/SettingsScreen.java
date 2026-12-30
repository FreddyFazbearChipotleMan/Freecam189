package com.yourname.freecam189;

import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class SettingsScreen extends GuiScreen {

    private final Settings settings;

    public SettingsScreen(Settings settings) {
        this.settings = settings;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        for (int row = 0; row < 3; row++) {
            int top = height / 2 - 76 + row * 24;
            buttonList.add(new GuiButton(row * 2, width / 2 - 110, top, 20, 20, "-"));
            buttonList.add(new GuiButton(row * 2 + 1, width / 2 + 90, top, 20, 20, "+"));
        }
        boolean[] on = {settings.keepSneak, settings.keepWalk, settings.keepJump,
                settings.keepSprint, settings.keepAttack, settings.keepUse};
        String[] names = {"sneak", "walk", "jump", "sprint", "attack", "use"};
        for (int i = 0; i < names.length; i++) {
            buttonList.add(new GuiButton(7 + i, width / 2 - 110 + (i % 2) * 112,
                    height / 2 + 2 + (i / 2) * 22, 108, 20,
                    "Keep " + names[i] + ": " + (on[i] ? "ON" : "OFF")));
        }
        buttonList.add(new GuiButton(13, width / 2 - 110, height / 2 + 68, 220, 20,
                "Camera tracks me: " + (settings.track ? "ON" : "OFF")));
        buttonList.add(new GuiButton(6, width / 2 - 50, height / 2 + 92, 100, 20, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) settings.speed *= 0.8;
        if (button.id == 1) settings.speed *= 1.25;
        if (button.id == 2) settings.smoothing -= 0.05;
        if (button.id == 3) settings.smoothing += 0.05;
        if (button.id == 4 && settings.fov > 0) settings.fov = settings.fov <= 10 ? 0 : settings.fov - 5;
        if (button.id == 5) settings.fov = settings.fov <= 0 ? 70 : settings.fov + 5;
        if (button.id == 6) {
            mc.displayGuiScreen(null);
            return;
        }
        if (button.id == 7) settings.keepSneak = !settings.keepSneak;
        if (button.id == 8) settings.keepWalk = !settings.keepWalk;
        if (button.id == 9) settings.keepJump = !settings.keepJump;
        if (button.id == 10) settings.keepSprint = !settings.keepSprint;
        if (button.id == 11) settings.keepAttack = !settings.keepAttack;
        if (button.id == 12) settings.keepUse = !settings.keepUse;
        if (button.id == 13) settings.track = !settings.track;
        settings.save();
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int top = height / 2 - 70;
        drawCenteredString(fontRendererObj, "Freecam Settings", width / 2, top - 26, 0xFFFFFF);
        drawCenteredString(fontRendererObj,
                String.format("Speed: %.1f blocks/s", settings.speed), width / 2, top, 0xFFFFFF);
        drawCenteredString(fontRendererObj,
                String.format("Smoothing: %.2f", settings.smoothing), width / 2, top + 24, 0xFFFFFF);
        drawCenteredString(fontRendererObj,
                settings.fov <= 0 ? "FOV: game default" : String.format("FOV: %.0f", settings.fov),
                width / 2, top + 48, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
