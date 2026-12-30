package dev.vexutility.screen;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.HighlighterModule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HighlighterSettingsScreen extends Screen {
    private final Screen parent;

    public HighlighterSettingsScreen(Screen parent) {
        super(Component.literal("Highlighter settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 2 - 44;

        addRenderableWidget(Button.builder(
                Component.literal("Color: " + HighlighterModule.colorName()),
                button -> {
                    HighlighterModule.cycleColor();
                    button.setMessage(Component.literal("Color: " + HighlighterModule.colorName()));
                }).bounds(center - 110, top, 220, 24).build());

        addRenderableWidget(Button.builder(
                Component.literal("Outline width: " + String.format("%.1f", ModConfig.outlineWidth)),
                button -> {
                    ModConfig.outlineWidth = ModConfig.outlineWidth >= 4.0F ? 1.0F : ModConfig.outlineWidth + 0.5F;
                    ModConfig.save();
                    button.setMessage(Component.literal("Outline width: " + String.format("%.1f", ModConfig.outlineWidth)));
                }).bounds(center - 110, top + 32, 220, 24).build());

        addRenderableWidget(Button.builder(
                Component.literal("Back"),
                button -> minecraft.setScreen(parent)
        ).bounds(center - 110, top + 64, 220, 24).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "HIGHLIGHTER", width / 2, height / 2 - 82, 0xD6B2FF);
        graphics.drawCenteredString(font, "Color and outline appearance", width / 2, height / 2 - 64, 0xA7A1B2);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
