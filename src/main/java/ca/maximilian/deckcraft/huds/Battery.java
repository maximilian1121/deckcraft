package ca.maximilian.deckcraft.huds;

import ca.maximilian.deckcraft.CustomHud;
import ca.maximilian.deckcraft.DeckCraftCommon;
import ca.maximilian.deckcraft.Util;
import ca.maximilian.deckcraft.config.Config;
import ca.maximilian.deckcraft.config.ScreenCoords;
import ca.maximilian.deckcraft.config.WidgetPosition;
import ca.maximilian.deckcraft.impl.linux.BatteryStatus;
import ca.maximilian.deckcraft.impl.linux.BatteryUtils;
import ca.maximilian.deckcraft.impl.linux.LinuxBattery;
import ca.maximilian.deckcraft.stubs.Graphics;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.awt.*;

public class Battery implements DeckcraftHud {
    private final LinuxBattery linuxBattery;

    public Battery() {
        linuxBattery = new LinuxBattery(BatteryUtils.listBatteries().getFirst());
    }

    @Override
    public int getWidth() {
        if (linuxBattery.getBatteryStatus() == BatteryStatus.CHARGING) {
            return 52;
        } else {
            return 36;
        }
    }

    @Override
    public int getHeight() {
        return 18;
    }

    @Override
    public WidgetPosition getPosition() {
        return Config.HANDLER.instance().battery_widget_position;
    }

    @Override
    public void setPosition(WidgetPosition position) {
        Config.HANDLER.instance().battery_widget_position = position;
    }

    @Override
    public void extractRenderState(Graphics graphics, float delta) {
        Minecraft mc = Minecraft.getInstance();

        ScreenCoords extractRenderStatePosition = this.getRenderPosition();
        int x = extractRenderStatePosition.x();
        int y = extractRenderStatePosition.y();

        graphics.drawEditingBg(this);

        int batteryLevel = linuxBattery.getBatteryLevel();
        float batteryLevelAlpha = batteryLevel / 100F;

        int fillAmount =
                (int) Math.clamp(
                        Math.ceil(Mth.lerp(batteryLevelAlpha, 2, 30)),
                        2,
                        30
                );

        int colorRed = Color.RED.getRGB();
        int colorYellow = Color.YELLOW.getRGB();
        int colorGreen = Color.GREEN.getRGB();

        int finalColour;

        if (batteryLevelAlpha < 0.5) {
            double localAlpha = batteryLevelAlpha * 2.0;
            finalColour = Util.lerpColor(localAlpha, colorRed, colorYellow);
        } else {
            double localAlpha = (batteryLevelAlpha - 0.5) * 2.0;
            finalColour = Util.lerpColor(localAlpha, colorYellow, colorGreen);
        }

        graphics.original.fill(
                x + 6, y+getHeight()/2-5,
                x+2 + fillAmount, y+getHeight()/2+5,
                finalColour
        );

        graphics.centeredText(
                mc.font,
                Component.literal(String.valueOf(batteryLevel)).append("%"),
                x + 19, y+getHeight()/2-4,
                0xFFFFFFFF
        );

        graphics.extractRenderStateSprite(
                DeckCraftCommon.id(
                        DeckCraftCommon.MOD_ID,
                        "textures/gui/battery_frame.png"
                ),
                x + 2, y+getHeight()/2-7, 0, 0, 32, 14
        );

        if (linuxBattery.getBatteryStatus() == BatteryStatus.CHARGING) {
            graphics.extractRenderStateSprite(
                    DeckCraftCommon.id(
                            DeckCraftCommon.MOD_ID,
                            "textures/gui/sprites/charging_state_icons.png"
                    ), x+35, y+1, 0, 0, 16, 16
            );
        }
    }

    @Override
    public boolean shouldRender() {
        return Config.HANDLER.instance().battery_widget;
    }
}
