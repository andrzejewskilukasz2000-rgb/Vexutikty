package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.HighlighterModule;
import dev.vexutility.module.PlayerLocatorModule;
import dev.vexutility.module.StarfallRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VexUtilityScreen extends Screen {
    private static final int PANEL_W = 520;
    private static final int PANEL_H = 330;
    private static final int ACCENT = 0xFFB77AFF;
    private static final int TEXT = 0xFFF2EDF8;
    private static final int MUTED = 0xFF9B93A8;
    private float openProgress;
    private int selectedTab;

    public VexUtilityScreen() {
        super(Component.literal("VEX Utility"));
    }

    private int panelX() { return (width - PANEL_W) / 2; }
    private int panelY() { return (height - PANEL_H) / 2 + Math.round((1.0F - openProgress) * 14.0F); }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        openProgress = Math.min(1.0F, openProgress + Math.max(0.035F, delta * 0.19F));
        int dim = Math.min(0xB0, 0x38 + ModConfig.uiDimLevel * 0x18);
        g.fill(0, 0, width, height, (dim << 24) | 0x00040A12);
        StarfallRenderer.renderMenuStars(g, width, height);

        int x = panelX();
        int y = panelY();
        g.fill(x - 3, y - 3, x + PANEL_W + 3, y + PANEL_H + 3, 0xFF251B31);
        g.fill(x - 1, y - 1, x + PANEL_W + 1, y + PANEL_H + 1, 0xFF8954B5);
        g.fill(x, y, x + PANEL_W, y + PANEL_H, 0xF510111A);
        g.fill(x, y, x + PANEL_W, y + 3, ACCENT);
        g.fill(x + 128, y + 3, x + PANEL_W, y + 4, 0xFF392A49);
        g.fill(x + PANEL_W - 3, y + 3, x + PANEL_W, y + PANEL_H - 3, 0xFF292033);
        g.fill(x, y + 3, x + 128, y + PANEL_H, 0xFF14131E);
        g.fill(x + 127, y + 3, x + 128, y + PANEL_H, 0xFF30263D);

        drawBrand(g, x, y);
        drawNavigation(g, x, y, mouseX, mouseY);
        if (selectedTab == 0) drawModules(g, x, y, mouseX, mouseY);
        else if (selectedTab == 1) drawAppearance(g, x, y, mouseX, mouseY);
        else if (selectedTab == 2) drawSkySettings(g, x, y, mouseX, mouseY);
        else drawCosmetics(g, x, y, mouseX, mouseY);
        drawFooter(g, x, y, mouseX, mouseY);
    }

    private void drawBrand(GuiGraphics g, int x, int y) {
        g.fill(x + 17, y + 17, x + 45, y + 45, 0xFF342344);
        g.fill(x + 21, y + 21, x + 41, y + 41, 0xFF9A5BD0);
        g.drawCenteredString(font, "V", x + 31, y + 27, 0xFFFFFFFF);
        g.drawString(font, "VEX", x + 54, y + 18, TEXT, false);
        g.drawString(font, "UTILITY CLIENT", x + 54, y + 33, MUTED, false);
        g.fill(x + 15, y + 57, x + 112, y + 58, 0xFF30283A);
    }

    private void drawNavigation(GuiGraphics g, int x, int y, int mx, int my) {
        drawNavItem(g, x, y + 76, "MODULES", 0, mx, my);
        drawNavItem(g, x, y + 113, "APPEARANCE", 1, mx, my);
        drawNavItem(g, x, y + 150, "SKY FX", 2, mx, my);
        drawNavItem(g, x, y + 187, "COSMETICS", 3, mx, my);
        g.drawString(font, "CLIENT", x + 18, y + 211, 0xFF71697D, false);
        g.drawString(font, "Fabric 1.21.11", x + 18, y + 226, MUTED, false);
        g.drawString(font, "VEX / BUILD", x + 18, y + PANEL_H - 25, 0xFF756C80, false);
    }

    private void drawNavItem(GuiGraphics g, int x, int y, String label, int tab, int mx, int my) {
        boolean active = selectedTab == tab;
        boolean hover = inside(mx, my, x + 12, y, 104, 29);
        if (active) {
            g.fill(x + 10, y, x + 116, y + 27, 0xFF352544);
            g.fill(x + 10, y + 5, x + 12, y + 22, ACCENT);
        } else if (hover) {
            g.fill(x + 10, y, x + 106, y + 27, 0xFF211E2A);
        }
        g.drawString(font, label, x + 25, y + 10, active ? TEXT : MUTED, false);
    }

    private void drawModules(GuiGraphics g, int x, int y, int mx, int my) {
        int left = x + 150;
        g.drawString(font, "MODULES", left, y + 22, TEXT, false);
        g.drawString(font, "Manage your visual tools", left, y + 37, MUTED, false);
        drawStatus(g, x + PANEL_W - 104, y + 20, "CLIENT READY", true);

        int cardY = y + 65;
        drawCard(g, left, cardY, 350, 70, inside(mx, my, left, cardY, 350, 70));
        g.fill(left + 14, cardY + 16, left + 17, cardY + 54, ACCENT);
        g.drawString(font, "ESP", left + 28, cardY + 15, TEXT, false);
        g.drawString(font, "Player outline renderer", left + 28, cardY + 31, MUTED, false);
        g.drawString(font, "Highlights loaded player entities", left + 28, cardY + 47, 0xFFB7AFC1, false);
        drawToggle(g, left + 286, cardY + 24, ModConfig.highlighterEnabled);

        int settingsY = cardY + 80;
        drawCard(g, left, settingsY, 350, 43, inside(mx, my, left, settingsY, 350, 43));
        g.drawString(font, "ESP SETTINGS", left + 15, settingsY + 15, TEXT, false);
        g.drawString(font, "›", left + 282, settingsY + 12, ACCENT, false);

        int locatorY = settingsY + 54;
        drawCard(g, left, locatorY, 350, 52, inside(mx, my, left, locatorY, 350, 52));
        g.drawString(font, "PLAYER LOCATOR", left + 14, locatorY + 9, TEXT, false);
        g.drawString(font, "Singleplayer only | direction line + distance", left + 14, locatorY + 27, MUTED, false);
        drawToggle(g, left + 286, locatorY + 12, ModConfig.playerLocatorEnabled);
    }

    private void drawAppearance(GuiGraphics g, int x, int y, int mx, int my) {
        int left = x + 150;
        g.drawString(font, "APPEARANCE", left, y + 22, TEXT, false);
        g.drawString(font, "Tune the VEX interface", left, y + 37, MUTED, false);

        int cardY = y + 65;
        drawCard(g, left, cardY, 350, 94, false);
        g.drawString(font, "BACKGROUND DIM", left + 15, cardY + 15, TEXT, false);
        g.drawString(font, "Controls how dark the game looks behind the menu.", left + 15, cardY + 32, MUTED, false);
        g.drawString(font, "LEVEL  " + ModConfig.uiDimLevel + " / 4", left + 15, cardY + 62, ACCENT, false);
        drawStepButton(g, left + 278, cardY + 57, "-", inside(mx, my, left + 278, cardY + 57, 25, 24), ModConfig.uiDimLevel > 1);
        drawStepButton(g, left + 310, cardY + 57, "+", inside(mx, my, left + 310, cardY + 57, 25, 24), ModConfig.uiDimLevel < 4);

        int previewY = cardY + 105;
        drawCard(g, left, previewY, 350, 67, false);
        g.drawString(font, "VEX PURPLE", left + 15, previewY + 13, TEXT, false);
        g.drawString(font, "Minimal dark surfaces with violet accents.", left + 15, previewY + 30, MUTED, false);
        g.fill(left + 15, previewY + 48, left + 335, previewY + 51, 0xFF33283F);
        g.fill(left + 15, previewY + 48, left + 94, previewY + 51, ACCENT);
    }

    private void drawSkySettings(GuiGraphics g, int x, int y, int mx, int my) {
        int left = x + 150;
        g.drawString(font, "SKY FX", left, y + 22, TEXT, false);
        g.drawString(font, "A little cosmic atmosphere, in every world", left, y + 37, MUTED, false);

        int cardY = y + 65;
        drawCard(g, left, cardY, 350, 65, inside(mx, my, left, cardY, 350, 65));
        g.drawString(font, "STARFALL", left + 15, cardY + 14, TEXT, false);
        g.drawString(font, "Animated falling stars during gameplay", left + 15, cardY + 32, MUTED, false);
        drawToggle(g, left + 286, cardY + 18, ModConfig.starfallEnabled);

        int densityY = cardY + 76;
        drawCard(g, left, densityY, 350, 88, false);
        g.drawString(font, "STAR DENSITY", left + 15, densityY + 14, TEXT, false);
        g.drawString(font, ModConfig.starfallDensity + " / 100", left + 15, densityY + 34, ACCENT, false);
        g.drawString(font, "LOW", left + 15, densityY + 61, MUTED, false);
        g.drawString(font, "HIGH", left + 253, densityY + 61, MUTED, false);
        g.fill(left + 48, densityY + 65, left + 246, densityY + 68, 0xFF40364B);
        int markerX = left + 48 + (int) (198 * (ModConfig.starfallDensity / 100.0));
        g.fill(left + 48, densityY + 64, markerX, densityY + 69, ACCENT);
        drawStepButton(g, left + 250, densityY + 27, "-", inside(mx, my, left + 250, densityY + 27, 25, 24), ModConfig.starfallDensity > 0);
        drawStepButton(g, left + 310, densityY + 27, "+", inside(mx, my, left + 310, densityY + 27, 25, 24), ModConfig.starfallDensity < 100);

        g.drawString(font, "Saved automatically", left + 15, y + 257, 0xFF777080, false);
    }

    private void drawCosmetics(GuiGraphics g, int x, int y, int mx, int my) {
        int left = x + 150;
        g.drawString(font, "COSMETICS", left, y + 22, TEXT, false);
        g.drawString(font, "Personal visual effects. Only you can see them.", left, y + 37, MUTED, false);
        String[] names = {"OFF", "VIOLET AURA", "MINT AURORA", "GOLDEN PIXELS"};
        String[] descriptions = {"All cosmetic particles disabled", "Soft violet sparkles around the screen edges", "Cool mint particles with a calm glow", "Warm golden pixel sparks"};
        int cardY = y + 65;
        drawCard(g, left, cardY, 350, 102, inside(mx, my, left, cardY, 350, 102));
        g.drawString(font, "EQUIPPED EFFECT", left + 15, cardY + 14, MUTED, false);
        g.drawString(font, names[ModConfig.cosmeticStyle], left + 15, cardY + 35, TEXT, false);
        g.drawString(font, descriptions[ModConfig.cosmeticStyle], left + 15, cardY + 55, MUTED, false);
        drawStepButton(g, left + 250, cardY + 70, "<", inside(mx, my, left + 250, cardY + 70, 25, 24), true);
        drawStepButton(g, left + 310, cardY + 70, ">", inside(mx, my, left + 310, cardY + 70, 25, 24), true);
        int previewY = cardY + 113;
        drawCard(g, left, previewY, 350, 58, false);
        g.drawString(font, "LIVE IN-GAME", left + 15, previewY + 12, TEXT, false);
        g.drawString(font, "Tiny animated particles, no gameplay impact.", left + 15, previewY + 30, MUTED, false);
        g.drawString(font, "Saved automatically", left + 15, y + 257, 0xFF777080, false);
    }

    private void drawFooter(GuiGraphics g, int x, int y, int mx, int my) {
        int closeX = x + PANEL_W - 91;
        int closeY = y + PANEL_H - 38;
        boolean hover = inside(mx, my, closeX, closeY, 76, 24);
        g.fill(closeX, closeY, closeX + 76, closeY + 24, hover ? 0xFF493354 : 0xFF292332);
        g.drawCenteredString(font, "CLOSE", closeX + 38, closeY + 8, TEXT);
        g.drawString(font, "VEX UTILITY  •  CLIENT MENU", x + 150, y + PANEL_H - 27, 0xFF777080, false);
    }

    private void drawCard(GuiGraphics g, int x, int y, int w, int h, boolean hover) {
        g.fill(x, y, x + w, y + h, hover ? 0xFF292332 : 0xFF1D1B27);
        g.fill(x, y, x + w, y + 1, hover ? 0xFF9C69C9 : 0xFF393143);
        g.fill(x, y + h - 1, x + w, y + h, 0xFF302A38);
    }

    private void drawToggle(GuiGraphics g, int x, int y, boolean enabled) {
        g.fill(x, y, x + 48, y + 22, enabled ? 0xFF50316C : 0xFF302D38);
        int knobX = enabled ? x + 29 : x + 4;
        g.fill(knobX, y + 4, knobX + 15, y + 18, enabled ? 0xFFE6CCFF : 0xFF8C8493);
        g.drawString(font, enabled ? "ON" : "OFF", x - 1, y + 28, enabled ? ACCENT : MUTED, false);
    }

    private void drawStatus(GuiGraphics g, int x, int y, String label, boolean ready) {
        g.fill(x, y, x + 88, y + 19, ready ? 0xFF20352F : 0xFF392B2B);
        g.drawCenteredString(font, label, x + 44, y + 6, ready ? 0xFF9DE5C8 : 0xFFFFB0B0);
    }

    private void drawStepButton(GuiGraphics g, int x, int y, String label, boolean hover, boolean active) {
        int color = !active ? 0xFF211F27 : hover ? 0xFF493354 : 0xFF302A38;
        g.fill(x, y, x + 25, y + 24, color);
        g.drawCenteredString(font, label, x + 12, y + 7, active ? TEXT : 0xFF696371);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int x = panelX();
        int y = panelY();
        if (inside(mouseX, mouseY, x + 12, y + 76, 104, 29)) { selectedTab = 0; return true; }
        if (inside(mouseX, mouseY, x + 12, y + 113, 104, 29)) { selectedTab = 1; return true; }
        if (inside(mouseX, mouseY, x + 12, y + 150, 104, 29)) { selectedTab = 2; return true; }
        if (inside(mouseX, mouseY, x + 12, y + 187, 104, 29)) { selectedTab = 3; return true; }

        int left = x + 150;
        if (selectedTab == 0) {
            int cardY = y + 65;
            if (inside(mouseX, mouseY, left, cardY, 350, 70)) {
                HighlighterModule.toggle();
                return true;
            }
            if (inside(mouseX, mouseY, left, cardY + 80, 350, 43)) {
                minecraft.setScreen(new HighlighterSettingsScreen(this));
                return true;
            }
            int locatorY = cardY + 80 + 54;
            if (inside(mouseX, mouseY, left, locatorY, 350, 52)) {
                PlayerLocatorModule.toggle();
                return true;
            }
        } else if (selectedTab == 1) {
            int cardY = y + 65;
            if (inside(mouseX, mouseY, left + 278, cardY + 57, 25, 24) && ModConfig.uiDimLevel > 1) {
                ModConfig.uiDimLevel--;
                ModConfig.save();
                return true;
            }
            if (inside(mouseX, mouseY, left + 310, cardY + 57, 25, 24) && ModConfig.uiDimLevel < 4) {
                ModConfig.uiDimLevel++;
                ModConfig.save();
                return true;
            }
        } else if (selectedTab == 2) {
            int cardY = y + 65;
            if (inside(mouseX, mouseY, left, cardY, 350, 65)) {
                ModConfig.starfallEnabled = !ModConfig.starfallEnabled;
                ModConfig.save();
                return true;
            }
            int densityY = cardY + 76;
            if (inside(mouseX, mouseY, left + 250, densityY + 27, 25, 24) && ModConfig.starfallDensity > 0) {
                ModConfig.starfallDensity = Math.max(0, ModConfig.starfallDensity - 5);
                ModConfig.save();
                return true;
            }
            if (inside(mouseX, mouseY, left + 310, densityY + 27, 25, 24) && ModConfig.starfallDensity < 100) {
                ModConfig.starfallDensity = Math.min(100, ModConfig.starfallDensity + 5);
                ModConfig.save();
                return true;
            }
        } else {
            int cardY = y + 65;
            if (inside(mouseX, mouseY, left + 250, cardY + 70, 25, 24)) {
                ModConfig.cosmeticStyle = (ModConfig.cosmeticStyle + 3) % 4;
                ModConfig.save();
                return true;
            }
            if (inside(mouseX, mouseY, left + 310, cardY + 70, 25, 24)) {
                ModConfig.cosmeticStyle = (ModConfig.cosmeticStyle + 1) % 4;
                ModConfig.save();
                return true;
            }
        }

        if (inside(mouseX, mouseY, x + PANEL_W - 91, y + PANEL_H - 38, 76, 24)) {
            onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
