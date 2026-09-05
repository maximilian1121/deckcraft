package ca.maximilian.deckcraft.stubs;

import ca.maximilian.deckcraft.CustomHud;
import ca.maximilian.deckcraft.DeckCraftCommon;
import ca.maximilian.deckcraft.huds.DeckcraftHud;
import ca.maximilian.deckcraft.impl.steam.FriendStatus;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.gui.GuiGraphicsExtractor;

//? >=1.21.11
import net.minecraft.client.renderer.RenderPipelines;

public class Graphics {
    //? if >=1.21.11 {
    public final GuiGraphicsExtractor original;

    public Graphics(GuiGraphicsExtractor original) {
        this.original = original;
    }
    //? } else {
    /*public final GuiGraphicsExtractor original;

    public Graphics(GuiGraphicsExtractor original) {
        this.original = original;
    }
    *///? }

    public void extractRenderStateSprite(
            Identifier identifier,
            int x, int y,
            int u, int v,
            int width, int height
            ) {
        this.original.blit(
                //? >=1.21.11
                RenderPipelines.GUI_TEXTURED,
                identifier, x, y, u, v, width, height, width, height);
    }

    private static float ELAPSED_FRAMES = 0;

    public void extractRenderStateFriendIndicator(
            int x, int y,
            FriendStatus friendStatus, float delta
    ) {
        ELAPSED_FRAMES += delta;

        Identifier identifier = DeckCraftCommon.id(
                DeckCraftCommon.MOD_ID,
                "textures/gui/sprites/friend_indicator.png"
        );

        int u = Math.clamp(
                friendStatus.ordinal() * 16,
                0, 48
        );

        int v = Math.round(
                ELAPSED_FRAMES / 30f % 4
        ) * 16;

        //? if >1.21.1 {
        this.original.blit(
                RenderPipelines.GUI_TEXTURED,
                identifier,
                x, y,
                u, v,
                16, 16,
                48, 64
        );
        //?} else {
    /*this.original.blit(
            identifier,
            x, y,
            16, 16,
            u, v,
            48, 64
    );*///?}
    }


    public void blitSprite(Identifier identifier,
                           int x, int y,
                           int width, int height) {

        //? >=1.21.1 && <1.21.11 {
        /*this.original.blitSprite(
                identifier,
                x, y, width, height
        );
        *///?} else if >=1.21.11 {
        this.original.blitSprite(
                RenderPipelines.GUI_TEXTURED,
                identifier,
                x, y, width, height
        );
        //?}
    }

    public void text(Font font, Component string, int x,
                     int y,
                     int color,
                     boolean dropShadow) {

        this.original.text(font, string, x, y, color, dropShadow);
    }

    public void centeredText(Font font, Component string, int x, int y, int color) {
        this.original.centeredText(font, string, x, y, color);
    }

    public void drawEditingBg(DeckcraftHud hud) {
        if (CustomHud.isEditing()) {
            int x = hud.getRenderPosition().x();
            int y = hud.getRenderPosition().y();
            this.original.fill(
                    x, y,
                    x + hud.getWidth(), y + hud.getHeight(),
                    0x40FFFFFF
            );
        }
    }
}
