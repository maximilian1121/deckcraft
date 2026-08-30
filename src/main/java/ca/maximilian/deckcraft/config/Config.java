package ca.maximilian.deckcraft.config;

import ca.maximilian.deckcraft.DeckCraftCommon;
import com.google.gson.GsonBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.minecraft.client.Minecraft;

public class Config {
    public static ConfigClassHandler<Config> HANDLER = ConfigClassHandler.createBuilder(Config.class)
            .id(DeckCraftCommon.id(DeckCraftCommon.MOD_ID, "config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(Minecraft.getInstance().gameDirectory.toPath().resolve("config/deckcraft_config.json5"))
                    .appendGsonBuilder(GsonBuilder::setPrettyPrinting)
                    .setJson5(true)
                    .build())
            .build();

    @SerialEntry
    public int steam_appid = 480;

    @SerialEntry
    public Boolean battery_widget = true;
    @SerialEntry
    public WidgetPosition battery_widget_position = new WidgetPosition(1, 0);

    @SerialEntry
    public Boolean friend_counts = true;
    @SerialEntry
    public Boolean online_friends = true;
    @SerialEntry
    public Boolean away_friends = false;
    @SerialEntry
    public Boolean offline_friends = false;
    @SerialEntry
    public WidgetPosition friend_counts_position = new WidgetPosition(1, 0.08695652F);
}
