package ca.maximilian.deckcraft.screens;

import ca.maximilian.deckcraft.CustomHud;
import ca.maximilian.deckcraft.DeckCraftCommon;
import ca.maximilian.deckcraft.Util;
import ca.maximilian.deckcraft.config.Config;
import ca.maximilian.deckcraft.config.WidgetPosition;
import ca.maximilian.deckcraft.huds.DeckcraftHud;
import ca.maximilian.deckcraft.stubs.Graphics;
import ca.maximilian.deckcraft.stubs.VersionAgnosticScreen;
import com.mojang.blaze3d.platform.Window;
import dev.isxander.yacl3.api.ButtonOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

//? if >=1.21.11 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? } else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
 *///?}

public class WidgetPositionerScreen extends VersionAgnosticScreen {
    private final Screen parent;
    private final Minecraft minecraft;
    private final ButtonOption option;

    private DeckcraftHud draggedWidget = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public WidgetPositionerScreen(Minecraft minecraft, Screen parent, Component title, ButtonOption option) {
        super(title);
        this.minecraft = minecraft;
        this.parent = parent;
        this.option = option;
    }

    @Override
    public void onClose() {
        Config.HANDLER.save();
        Util.setScreen(this.parent);
    }

    private void onClose(Button button) {
        this.onClose();
    }

    @Override
    public void init() {
        super.init();
        Window window = minecraft.getWindow();

        int buttonWidth = 100;
        int buttonHeight = 20;

        Button exitButton = Button.builder(
                        Component.translatable("deckcraft.gui.config.positioner.exit"),
                        this::onClose
                )
                .bounds(
                        window.getGuiScaledWidth() / 2 - buttonWidth / 2,
                        window.getGuiScaledHeight() / 2 - buttonHeight / 2,
                        buttonWidth,
                        buttonHeight
                )
                .build();

        this.addRenderableWidget(exitButton);
    }

    private void extractRenderStateCustomBackground(Graphics graphics, int mouseX, int mouseY, float delta) {
        Window window = minecraft.getWindow();

        int paneWidth = 150;
        int paneHeight = 120;

        int paneLeft = window.getGuiScaledWidth() / 2 - paneWidth / 2;
        int paneTop = window.getGuiScaledHeight() / 2 - paneHeight / 2;

        graphics.blitSprite(
                DeckCraftCommon.id(DeckCraftCommon.MOD_ID, "bg"),
                paneLeft, paneTop,
                paneWidth, paneHeight
        );

        graphics.text(
                minecraft.font,
                Component.translatable("deckcraft.gui.config.positioner.title"),
                paneLeft + 5, paneTop + 5, -12566464, false
        );
    }

    //? if >1.21.11 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        extractRenderStateCustomBackground(new Graphics(graphics), mouseX, mouseY, delta);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        DeckCraftCommon.customHud.extractRenderStateEditing(new Graphics(graphics), delta);
    }
    //?} else {
    /*@Override
    public void extractRenderStateBackground(GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
        return;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float delta) {
        if (this.minecraft.level == null) {
            this.extractRenderStatePanorama(guiGraphics, delta);
        }
        //super.extractRenderStateBlurredBackground(guiGraphics);
        this.extractRenderStateMenuBackground(guiGraphics);
        extractRenderStateCustomBackground(new Graphics(guiGraphics), mouseX, mouseY, delta);
        super.render(guiGraphics, mouseX, mouseY, delta);
        DeckCraftCommon.customHud.extractRenderStateEditing(new Graphics(guiGraphics), delta);
    }
    *///?}

    // --- Version-Agnostic Mouse Handlers ---

    @Override
    public boolean onMouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) { // Left click
            Window window = this.minecraft.getWindow();
            int screenWidth = window.getGuiScaledWidth();
            int screenHeight = window.getGuiScaledHeight();

            List<DeckcraftHud> widgets = CustomHud.getWidgets();

            for (int i = widgets.size() - 1; i >= 0; i--) {
                DeckcraftHud widget = widgets.get(i);
                WidgetPosition pos = widget.getPosition();

                int w = widget.getWidth();
                int h = widget.getHeight();

                int currentAbsX = (int) Math.round((screenWidth - w) * pos.x());
                int currentAbsY = (int) Math.round((screenHeight - h) * pos.y());

                if (mouseX >= currentAbsX && mouseX <= currentAbsX + w &&
                        mouseY >= currentAbsY && mouseY <= currentAbsY + h) {

                    this.draggedWidget = widget;
                    this.dragOffsetX = (int) mouseX - currentAbsX;
                    this.dragOffsetY = (int) mouseY - currentAbsY;
                    return true;
                }
            }
        }
        return super.onMouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean onMouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.draggedWidget != null) {
            Window window = this.minecraft.getWindow();
            int screenWidth = window.getGuiScaledWidth();
            int screenHeight = window.getGuiScaledHeight();

            int w = this.draggedWidget.getWidth();
            int h = this.draggedWidget.getHeight();

            int newAbsX = (int) mouseX - this.dragOffsetX;
            int newAbsY = (int) mouseY - this.dragOffsetY;

            newAbsX = Math.clamp(newAbsX, 0, screenWidth - w);
            newAbsY = Math.clamp(newAbsY, 0, screenHeight - h);

            float newRelX = (screenWidth - w > 0) ? (float) newAbsX / (screenWidth - w) : 0f;
            float newRelY = (screenHeight - h > 0) ? (float) newAbsY / (screenHeight - h) : 0f;

            this.draggedWidget.setPosition(new WidgetPosition(newRelX, newRelY));

            return true;
        }
        return super.onMouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean onMouseReleased(double mouseX, double mouseY, int button) {
        if (this.draggedWidget != null && button == 0) {
            this.draggedWidget = null;
            return true;
        }
        return super.onMouseReleased(mouseX, mouseY, button);
    }
}