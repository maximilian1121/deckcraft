package ca.maximilian.deckcraft.config;

import ca.maximilian.deckcraft.Util;
import ca.maximilian.deckcraft.screens.WidgetPositionerScreen;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen; // Ensure this import is present
import net.minecraft.network.chat.Component;

public class YACLScreen {
    private static final Minecraft mc = Minecraft.getInstance();

    // Changed from a static variable to a static method
    public static Screen generateScreen(Screen parent) {
        Config.HANDLER.load();
        final Config CONFIG_INSTANCE = Config.HANDLER.instance();
        return YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("deckcraft.gui.config.title"))
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("deckcraft.gui.config.main_category.title"))
                        .tooltip(Component.translatable("deckcraft.gui.config.main_category.tooltip"))
                        .option(ButtonOption.createBuilder()
                                .name(Component.translatable("deckcraft.gui.config.main_category.open_positioner.title"))
                                .action((screen, opt) -> {
                                    Config.HANDLER.save();
                                    Util.setScreen(new WidgetPositionerScreen(mc, screen, Component.translatable("deckcraft.gui.config.main_category.open_positioner.title"), opt));
                                })
                                .build())
                        .option(Option.<Boolean>createBuilder()
                                .name(Component.translatable("deckcraft.gui.config.main_category.battery_overlay.title"))
                                .description(OptionDescription.of(Component.translatable("deckcraft.gui.config.main_category.battery_overlay.tooltip")))
                                .binding(true, () -> CONFIG_INSTANCE.battery_widget, newVal -> CONFIG_INSTANCE.battery_widget = newVal)
                                .controller(TickBoxControllerBuilder::create)
                                .build())
                        .group(OptionGroup.createBuilder()
                                .name(Component.translatable("deckcraft.gui.config.main_category.friend_count_group.title"))
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("deckcraft.gui.config.main_category.friend_counts.title"))
                                        .description(OptionDescription.of(Component.translatable("deckcraft.gui.config.main_category.friend_counts.tooltip")))
                                        .binding(true, () -> CONFIG_INSTANCE.friend_counts, newVal -> CONFIG_INSTANCE.friend_counts = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("deckcraft.gui.config.main_category.online.title"))
                                        .description(OptionDescription.of(Component.translatable("deckcraft.gui.config.main_category.online.tooltip")))
                                        .binding(true, () -> CONFIG_INSTANCE.online_friends, newVal -> CONFIG_INSTANCE.online_friends = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("deckcraft.gui.config.main_category.away.title"))
                                        .description(OptionDescription.of(Component.translatable("deckcraft.gui.config.main_category.away.tooltip")))
                                        .binding(false, () -> CONFIG_INSTANCE.away_friends, newVal -> CONFIG_INSTANCE.away_friends = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .option(Option.<Boolean>createBuilder()
                                        .name(Component.translatable("deckcraft.gui.config.main_category.offline.title"))
                                        .description(OptionDescription.of(Component.translatable("deckcraft.gui.config.main_category.offline.tooltip")))
                                        .binding(false, () -> CONFIG_INSTANCE.offline_friends, newVal -> CONFIG_INSTANCE.offline_friends = newVal)
                                        .controller(TickBoxControllerBuilder::create)
                                        .build())
                                .build())
                        .build())
                .category(ConfigCategory.createBuilder()
                        .name(Component.translatable("deckcraft.gui.config.steam_category.title"))
                        .tooltip(Component.translatable("deckcraft.gui.config.steam_category.tooltip"))
                        .option(Option.<Integer>createBuilder()
                                .name(Component.translatable("deckcraft.gui.config.steam_category.steam_appid.title"))
                                .description(OptionDescription.of(Component.translatable("deckcraft.gui.config.steam_category.steam_appid.tooltip")))
                                .binding(480, () -> CONFIG_INSTANCE.steam_appid, newVal -> CONFIG_INSTANCE.steam_appid = newVal)
                                .controller(IntegerFieldControllerBuilder::create)
                                .build())
                        .build())
                .save(Config.HANDLER::save)
                .build()
                .generateScreen(parent);
    }
}
