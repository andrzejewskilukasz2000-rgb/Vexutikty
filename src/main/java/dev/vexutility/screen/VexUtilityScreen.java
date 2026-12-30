package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.HighlighterModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VexUtilityScreen extends Screen {
    public VexUtilityScreen() {
        super(Component.literal("VEX UTILITY"));
    }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 2 - 72;

        addRenderableWidget(Button.builder(
                Component.literal("Highlighter  " + (ModConfig.highlighterEnabled ? "ON" : "OFF")),
                button -> {
                    HighlighterModule.toggle();
                    button.setMessage(Component.literal("Highlighter  " + (ModConfig.highlighterEnabled ? "ON" : "OFF")));
                }).bounds(center - 110, top, 220, 24).build());

        addRenderableWidget(Button.builder(
                Component.literal("Highlighter settings"),
                button -> minecraft.setScreen(new HighlighterSettingsScreen(this))
        ).bounds(center - 110, top + 32, 220, 24).build());

        addRenderableWidget(Button.builder(
                Component.literal("Done"),
                button -> onClose()
        ).bounds(center - 110, top + 64, 220, 24).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        int center = width / 2;
        graphics.drawCenteredString(font, "VEX UTILITY", center, height / 2 - 112, 0xD6B2FF);
        graphics.drawCenteredString(font, "A small, clean toolkit for your world", center, height / 2 - 94, 0xA7A1B2);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
