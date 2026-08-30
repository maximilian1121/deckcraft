package ca.maximilian.deckcraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Util {
    public static int lerpColor(double delta, int startColor, int endColor) {
        int r = (int) Mth.lerp(delta, (startColor >> 16) & 0xFF, (endColor >> 16) & 0xFF);
        int g = (int) Mth.lerp(delta, (startColor >> 8) & 0xFF, (endColor >> 8) & 0xFF);
        int b = (int) Mth.lerp(delta, startColor & 0xFF, endColor & 0xFF);
        int a = (int) Mth.lerp(delta, (startColor >> 24) & 0xFF, (endColor >> 24) & 0xFF);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static @Nullable Screen getCurrentScreen() {
        return Minecraft.getInstance().gui.screen();
    }

    public static void setScreen(@Nullable Screen screen) {
        assert screen != null;
        Minecraft.getInstance().setScreenAndShow(screen);
    }
}
