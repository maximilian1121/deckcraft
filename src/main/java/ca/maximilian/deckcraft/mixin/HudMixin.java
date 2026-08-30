package ca.maximilian.deckcraft.mixin;

import ca.maximilian.deckcraft.DeckCraftCommon;
import ca.maximilian.deckcraft.Util;
import ca.maximilian.deckcraft.stubs.Graphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.minecraft.client.gui.screens.LevelLoadingScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    //? >=26.2 {
    @Shadow
    public abstract boolean isHidden();
    //? }

    @Inject(
            method = "extractRenderState",
            at = @At("TAIL")
    )
    private void afterBossOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        //? <26.2
        //if (minecraft.options.hideGui) return;
        //? >= 26.2
        if (this.isHidden()) return;
        if (Util.getCurrentScreen() instanceof LevelLoadingScreen) return;
        DeckCraftCommon.customHud.extractRenderStateHud(new Graphics(graphics), deltaTracker.getRealtimeDeltaTicks());
    }
}
