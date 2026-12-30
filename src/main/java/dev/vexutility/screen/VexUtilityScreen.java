package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.AutoCrystalModule;
import dev.vexutility.module.AutoSwingModule;
import dev.vexutility.module.HighlighterModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VexUtilityScreen extends Screen {
    private float openProgress;
    private static final int PANEL_W = 310;
    private static final int PANEL_H = 330;

    public VexUtilityScreen() { super(Component.literal("VEX Utility")); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        openProgress = Math.min(1.0F, openProgress + Math.max(0.025F, delta * 0.16F));
        renderBackground(g, mouseX, mouseY, delta);
        int x = (width - PANEL_W) / 2;
        int y = (height - PANEL_H) / 2 + Math.round((1.0F - openProgress) * 18.0F);
        g.fill(0, 0, width, height, 0x66060910);
        g.fill(x - 1, y - 1, x + PANEL_W + 1, y + PANEL_H + 1, 0xFF9B5CFF);
        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xF510121C);
        g.fill(x + 1, y + 1, x + PANEL_W - 1, y + 3, 0xFFB77AFF);
        g.fill(x + 14, y + 18, x + PANEL_W - 14, y + 19, 0x443F3652);

        int cardX = x + 14, cardW = PANEL_W - 28;
        int highY = y + 30;
        drawCard(g, cardX, highY, cardW, 46, inside(mouseX, mouseY, cardX, highY, cardW, 46));
        g.fill(cardX + 12, highY + 10, cardX + 15, highY + 36, 0xFFB66CFF);
        g.drawString(font, "ESP", cardX + 24, highY + 16, 0xFFF0E8F7, false);
        drawPill(g, cardX + cardW - 62, highY + 13, ModConfig.highlighterEnabled ? "ON" : "OFF", ModConfig.highlighterEnabled);

        int settingsY = highY + 54;
        drawCard(g, cardX, settingsY, cardW, 30, inside(mouseX, mouseY, cardX, settingsY, cardW, 30));
        g.drawString(font, "ESP settings", cardX + 13, settingsY + 11, 0xFFE0D6EC, false);
        g.drawString(font, "›", cardX + cardW - 20, settingsY + 8, 0xFFB66CFF, false);

        int swingY = settingsY + 38;
        drawCard(g, cardX, swingY, cardW, 46, inside(mouseX, mouseY, cardX, swingY, cardW, 46));
        g.fill(cardX + 12, swingY + 10, cardX + 15, swingY + 36, 0xFF7EDBC4);
        g.drawString(font, "Triggerbot", cardX + 24, swingY + 16, 0xFFF0E8F7, false);
        drawPill(g, cardX + cardW - 62, swingY + 13, ModConfig.autoSwingEnabled ? "ON" : "OFF", ModConfig.autoSwingEnabled);

        int crystalY = swingY + 54;
        drawCard(g, cardX, crystalY, cardW, 46, inside(mouseX, mouseY, cardX, crystalY, cardW, 46));
        g.fill(cardX + 12, crystalY + 10, cardX + 15, crystalY + 36, 0xFF7C9BFF);
        g.drawString(font, "Auto Crystal", cardX + 24, crystalY + 16, 0xFFF0E8F7, false);
        drawPill(g, cardX + cardW - 62, crystalY + 13, ModConfig.autoCrystalEnabled ? "ON" : "OFF", ModConfig.autoCrystalEnabled);

        int crystalSettingsY = crystalY + 54;
        drawCard(g, cardX, crystalSettingsY, cardW, 30, inside(mouseX, mouseY, cardX, crystalSettingsY, cardW, 30));
        g.drawString(font, "Auto Crystal settings", cardX + 13, crystalSettingsY + 11, 0xFFE0D6EC, false);
        g.drawString(font, "›", cardX + cardW - 20, crystalSettingsY + 8, 0xFFB66CFF, false);

        int closeY = y + PANEL_H - 35;
        boolean closeHover = inside(mouseX, mouseY, x + PANEL_W - 90, closeY, 76, 24);
        g.fill(x + PANEL_W - 90, closeY, x + PANEL_W - 14, closeY + 24, closeHover ? 0xFF493354 : 0xFF292332);
        g.drawCenteredString(font, "CLOSE", x + PANEL_W - 52, closeY + 8, 0xFFE5D9F0);
    }

    private void drawCard(GuiGraphics g, int x, int y, int w, int h, boolean hover) {
        g.fill(x, y, x + w, y + h, hover ? 0xFF282132 : 0xFF1D1B27);
        g.fill(x, y, x + w, y + 1, hover ? 0xFF9C69C9 : 0xFF393143);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF302A38);
    }
    private void drawPill(GuiGraphics g, int x, int y, String text, boolean enabled) {
        g.fill(x, y, x + 48, y + 20, enabled ? 0xFF3B2850 : 0xFF302D36);
        g.drawCenteredString(font, text, x + 24, y + 6, enabled ? 0xFFD8B5FF : 0xFF99919F);
    }
    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int x = (width - PANEL_W) / 2, y = (height - PANEL_H) / 2;
        int cardX = x + 14, cardW = PANEL_W - 28;
        int highY = y + 30;
        int settingsY = highY + 54;
        int swingY = settingsY + 38;
        int crystalY = swingY + 54;
        int crystalSettingsY = crystalY + 54;
        if (inside(mouseX, mouseY, cardX, highY, cardW, 46)) { HighlighterModule.toggle(); return true; }
        if (inside(mouseX, mouseY, cardX, settingsY, cardW, 30)) {
            minecraft.setScreen(new HighlighterSettingsScreen(this)); return true;
        }
        if (inside(mouseX, mouseY, cardX, swingY, cardW, 46)) { AutoSwingModule.toggle(); return true; }
        if (inside(mouseX, mouseY, cardX, crystalY, cardW, 46)) { AutoCrystalModule.toggle(); return true; }
        if (inside(mouseX, mouseY, cardX, crystalSettingsY, cardW, 30)) {
            minecraft.setScreen(new AutoCrystalSettingsScreen(this)); return true;
        }
        if (inside(mouseX, mouseY, x + PANEL_W - 90, y + PANEL_H - 35, 76, 24)) { onClose(); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    @Override public boolean isPauseScreen() { return false; }
}
