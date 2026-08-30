package ca.maximilian.deckcraft.huds;

import ca.maximilian.deckcraft.config.Config;
import ca.maximilian.deckcraft.config.ScreenCoords;
import ca.maximilian.deckcraft.config.WidgetPosition;
import ca.maximilian.deckcraft.stubs.Graphics;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public interface DeckcraftHud {
    public void extractRenderState(Graphics graphics, float delta);

    boolean shouldRender();

    int getWidth();
    int getHeight();

    default ScreenCoords getRenderPosition() {
        Window window = Minecraft.getInstance().getWindow();
        WidgetPosition widgetPosition = getPosition();

        int screenWidth = window.getGuiScaledWidth();
        int screenHeight = window.getGuiScaledHeight();

        int x = Math.round((screenWidth - getWidth()) * widgetPosition.x());
        int y = Math.round((screenHeight - getHeight()) * widgetPosition.y());

        return new ScreenCoords(x, y);
    }

    WidgetPosition getPosition();
    void setPosition(WidgetPosition position);
}
