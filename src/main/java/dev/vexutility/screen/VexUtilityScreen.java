package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.AutoSwingModule;
import dev.vexutility.module.HighlighterModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VexUtilityScreen extends Screen {
    private float openProgress;
    private static final int PANEL_W = 310;
    private static final int PANEL_H = 280;

    public VexUtilityScreen() { super(Component.literal("VEX UTILITY")); }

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
        g.fill(x + 14, y + 48, x + PANEL_W - 14, y + 49, 0x443F3652);
        g.drawString(font, "VEX", x + 18, y + 16, 0xFFF2E8FF, false);
        g.drawString(font, "UTILITY CLIENT", x + 48, y + 17, 0xFFBCA4D7, false);
        g.drawString(font, "CLIENT MODULES", x + 18, y + 38, 0xFF8F829F, false);

        int cardX = x + 14, cardW = PANEL_W - 28, cardY = y + 60;
        drawCard(g, cardX, cardY, cardW, 54, inside(mouseX, mouseY, cardX, cardY, cardW, 54));
        g.fill(cardX + 12, cardY + 13, cardX + 15, cardY + 41, 0xFFB66CFF);
        g.drawString(font, "Highlighter", cardX + 24, cardY + 12, 0xFFF0E8F7, false);
        g.drawString(font, "Outline loaded player entities", cardX + 24, cardY + 28, 0xFF968CA3, false);
        drawPill(g, cardX + cardW - 62, cardY + 17, ModConfig.highlighterEnabled ? "ON" : "OFF", ModConfig.highlighterEnabled);

        int settingsY = cardY + 64;
        drawCard(g, cardX, settingsY, cardW, 38, inside(mouseX, mouseY, cardX, settingsY, cardW, 38));
        g.drawString(font, "Highlighter settings", cardX + 13, settingsY + 14, 0xFFE0D6EC, false);
        g.drawString(font, "›", cardX + cardW - 20, settingsY + 12, 0xFFB66CFF, false);

        int autoY = cardY + 110;
        drawCard(g, cardX, autoY, cardW, 54, inside(mouseX, mouseY, cardX, autoY, cardW, 54));
        g.fill(cardX + 12, autoY + 13, cardX + 15, autoY + 41, 0xFF7EDBC4);
        g.drawString(font, "Auto Swing", cardX + 24, autoY + 12, 0xFFF0E8F7, false);
        g.drawString(font, "Singleplayer only · 90% charge · 3 blocks", cardX + 24, autoY + 28, 0xFF968CA3, false);
        drawPill(g, cardX + cardW - 62, autoY + 17, ModConfig.autoSwingEnabled ? "ON" : "OFF", ModConfig.autoSwingEnabled);

        int closeY = y + PANEL_H - 35;
        boolean closeHover = inside(mouseX, mouseY, x + PANEL_W - 90, closeY, 76, 24);
        g.fill(x + PANEL_W - 90, closeY, x + PANEL_W - 14, closeY + 24, closeHover ? 0xFF493354 : 0xFF292332);
        g.drawCenteredString(font, "CLOSE", x + PANEL_W - 52, closeY + 8, 0xFFE5D9F0);
        g.drawString(font, "RIGHT ALT  ·  MENU", x + 17, y + PANEL_H - 25, 0xFF756A82, false);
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
        if (inside(mouseX, mouseY, cardX, y + 60, cardW, 54)) { HighlighterModule.toggle(); return true; }
        if (inside(mouseX, mouseY, cardX, y + 124, cardW, 38)) {
            minecraft.setScreen(new HighlighterSettingsScreen(this)); return true;
        }
        if (inside(mouseX, mouseY, cardX, y + 170, cardW, 54)) { AutoSwingModule.toggle(); return true; }
        if (inside(mouseX, mouseY, x + PANEL_W - 90, y + PANEL_H - 35, 76, 24)) { onClose(); return true; }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    @Override public boolean isPauseScreen() { return false; }
}
