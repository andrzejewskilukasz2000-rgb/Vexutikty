package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.AutoCrystalModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AutoCrystalSettingsScreen extends Screen {
    private final Screen parent;
    private float openProgress;
    private boolean dragging;

    public AutoCrystalSettingsScreen(Screen parent) {
        super(Component.literal("Auto Crystal settings"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        openProgress = Math.min(1.0F, openProgress + Math.max(0.025F, delta * 0.16F));
        renderBackground(g, mouseX, mouseY, delta);
        int w = 286, h = 190;
        int x = (width - w) / 2;
        int y = (height - h) / 2 + Math.round((1.0F - openProgress) * 14.0F);
        g.fill(0, 0, width, height, 0x66060910);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF9B5CFF);
        g.fill(x, y, x + w, y + h, 0xF510121C);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, 0xFFB77AFF);
        g.drawString(font, "AUTO CRYSTAL", x + 16, y + 16, 0xFFF2E8FF, false);
        g.drawString(font, "SINGLEPLAYER ONLY", x + 16, y + 34, 0xFF8F829F, false);

        int rowX = x + 14, rowY = y + 58, rowW = w - 28;
        g.fill(rowX, rowY, rowX + rowW, rowY + 76, 0xFF1D1B27);
        g.fill(rowX, rowY, rowX + rowW, rowY + 1, 0xFF393143);
        g.drawString(font, "Break-place speed", rowX + 12, rowY + 10, 0xFFEDE5F3, false);
        g.drawString(font, ModConfig.autoCrystalRate + " / second", rowX + rowW - 88, rowY + 10, 0xFFD8B5FF, false);

        int trackX = rowX + 14, trackY = rowY + 48, trackW = rowW - 28;
        g.fill(trackX, trackY, trackX + trackW, trackY + 5, 0xFF393342);
        int fillW = Math.round((ModConfig.autoCrystalRate - 1) / 19.0F * trackW);
        g.fill(trackX, trackY, trackX + fillW, trackY + 5, 0xFFB66CFF);
        int knobX = trackX + fillW;
        g.fill(knobX - 4, trackY - 4, knobX + 5, trackY + 9, 0xFFF0D9FF);
        g.drawString(font, "1", trackX, trackY + 14, 0xFF92869E, false);
        g.drawString(font, "20", trackX + trackW - 10, trackY + 14, 0xFF92869E, false);

        int backY = y + h - 34;
        boolean hover = mouseX >= x + w - 88 && mouseX <= x + w - 14
                && mouseY >= backY && mouseY <= backY + 22;
        g.fill(x + w - 88, backY, x + w - 14, backY + 22, hover ? 0xFF493354 : 0xFF292332);
        g.drawCenteredString(font, "BACK", x + w - 51, backY + 7, 0xFFE5D9F0);
    }

    private void updateRate(double mouseX) {
        int w = 286;
        int x = (width - w) / 2;
        int trackX = x + 14 + 14;
        int trackW = w - 28 - 28;
        double normalized = Math.max(0.0D, Math.min(1.0D, (mouseX - trackX) / trackW));
        AutoCrystalModule.setRate(1 + (int) Math.round(normalized * 19.0D));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int w = 286, h = 190;
        int x = (width - w) / 2, y = (height - h) / 2;
        int rowX = x + 14, rowY = y + 58, rowW = w - 28;
        if (mouseX >= rowX + 14 && mouseX <= rowX + rowW - 14
                && mouseY >= rowY + 38 && mouseY <= rowY + 64) {
            dragging = true;
            updateRate(mouseX);
            return true;
        }
        if (mouseX >= x + w - 88 && mouseX <= x + w - 14
                && mouseY >= y + h - 34 && mouseY <= y + h - 12) {
            minecraft.setScreen(parent);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            updateRate(mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override public boolean isPauseScreen() { return false; }
}
