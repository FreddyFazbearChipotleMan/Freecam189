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
            int top = height / 2 - 50 + row * 24;
            buttonList.add(new GuiButton(row * 2, width / 2 - 110, top, 20, 20, "-"));
            buttonList.add(new GuiButton(row * 2 + 1, width / 2 + 90, top, 20, 20, "+"));
        }
        buttonList.add(new GuiButton(6, width / 2 - 50, height / 2 + 34, 100, 20, "Done"));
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
        settings.save();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int top = height / 2 - 44;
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
