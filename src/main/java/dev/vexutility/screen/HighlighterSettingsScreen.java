package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.HighlighterModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HighlighterSettingsScreen extends Screen {
    private final Screen parent;
    private float openProgress;

    public HighlighterSettingsScreen(Screen parent) {
        super(Component.literal("ESP settings"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        openProgress = Math.min(1.0F, openProgress + Math.max(0.025F, delta * 0.16F));
        renderBackground(g, mouseX, mouseY, delta);

        int w = 286;
        int h = 190;
        int x = (width - w) / 2;
        int y = (height - h) / 2 + Math.round((1.0F - openProgress) * 14.0F);

        g.fill(0, 0, width, height, 0x66060910);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF9B5CFF);
        g.fill(x, y, x + w, y + h, 0xF510121C);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, 0xFFB77AFF);
        g.drawString(font, "ESP", x + 16, y + 16, 0xFFF2E8FF, false);
        g.drawString(font, "VISUAL APPEARANCE", x + 16, y + 34, 0xFF92869E, false);

        int rowX = x + 14;
        int rowW = w - 28;
        int colorY = y + 58;
        drawRow(g, rowX, colorY, rowW, 42, inside(mouseX, mouseY, rowX, colorY, rowW, 42));
        g.drawString(font, "Outline color", rowX + 12, colorY + 8, 0xFFEDE5F3, false);
        g.drawString(font, HighlighterModule.colorName(), rowX + 12, colorY + 23, 0xFFBBA6CE, false);
        int color = ModConfig.highlighterColor;
        g.fill(rowX + rowW - 34, colorY + 9, rowX + rowW - 14, colorY + 29, 0xFF000000 | color);
        g.fill(rowX + rowW - 35, colorY + 8, rowX + rowW - 13, colorY + 30, 0xFFB8A0C8);

        int widthY = y + 108;
        drawRow(g, rowX, widthY, rowW, 34, inside(mouseX, mouseY, rowX, widthY, rowW, 34));
        g.drawString(font, "Outline thickness", rowX + 12, widthY + 12, 0xFFEDE5F3, false);
        g.drawString(font, String.format("%.1f", ModConfig.outlineWidth), rowX + rowW - 42, widthY + 12, 0xFFBBA6CE, false);

        int backY = y + h - 34;
        boolean backHover = inside(mouseX, mouseY, x + w - 88, backY, 74, 22);
        g.fill(x + w - 88, backY, x + w - 14, backY + 22, backHover ? 0xFF493354 : 0xFF292332);
        g.drawCenteredString(font, "BACK", x + w - 51, backY + 7, 0xFFE5D9F0);
    }

    private void drawRow(GuiGraphics g, int x, int y, int w, int h, boolean hover) {
        g.fill(x, y, x + w, y + h, hover ? 0xFF282132 : 0xFF1D1B27);
        g.fill(x, y, x + w, y + 1, hover ? 0xFF9C69C9 : 0xFF393143);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int w = 286;
        int h = 190;
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        int rowX = x + 14;
        int rowW = w - 28;

        if (inside(mouseX, mouseY, rowX, y + 58, rowW, 42)) {
            HighlighterModule.cycleColor();
            return true;
        }
        if (inside(mouseX, mouseY, rowX, y + 108, rowW, 34)) {
            ModConfig.outlineWidth = ModConfig.outlineWidth >= 4.0F ? 1.0F : ModConfig.outlineWidth + 0.5F;
            ModConfig.save();
            return true;
        }
        if (inside(mouseX, mouseY, x + w - 88, y + h - 34, 74, 22)) {
            minecraft.setScreen(parent);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
