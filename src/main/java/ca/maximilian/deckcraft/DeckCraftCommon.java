package ca.maximilian.deckcraft;

import ca.maximilian.deckcraft.config.Config;
import com.codedisaster.steamworks.SteamAPI;
import com.codedisaster.steamworks.SteamException;
import com.codedisaster.steamworks.SteamLibraryLoader;
import com.codedisaster.steamworks.SteamLibraryLoaderLwjgl3;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class DeckCraftCommon {
    public static final CustomHud customHud = new CustomHud();

    /**This logger is used to write text to the console and the log file.
     * It is considered best practice to use your mod id as the logger's name.
     * That way, it's clear which mod wrote info, warnings, and errors.
     */
    public static final String MOD_ID = /*$ mod_id*/ "deckcraft";
    public static final Logger LOGGER = LoggerFactory.getLogger("deckcraft");
    public static final String VERSION = /*$ mod_version*/ "0.1.0";
    public static final String MINECRAFT = /*$ minecraft*/ "26.2";

    /**
     * Adapts to the {@link Identifier} changes introduced in 1.21.
     */
    public static Identifier id(String namespace, String path) {
        //? if <1.21 {
        /*return new Identifier(namespace, path);
         *///?} else
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public enum SteamStatus {
        NOT_STARTED,
        STARTED,
        FAILED,
    }

    private static SteamStatus STEAM_STATUS = SteamStatus.NOT_STARTED;

    public static SteamStatus getSteamStatus() {
        return STEAM_STATUS;
    }

    public static void init() {
        Config.HANDLER.load();
        Config config = Config.HANDLER.instance();
        try {
            File steamAppidFile = Path.of(Minecraft.getInstance().gameDirectory.toURI()).resolve("steam_appid.txt").toFile();

            if (steamAppidFile.exists()) {
                String appIdStr = String.valueOf(config.steam_appid);
                Files.writeString(steamAppidFile.toPath(), appIdStr, StandardCharsets.UTF_8);

                LOGGER.info("Re-applied steam_appid.txt to {}",  appIdStr);
            } else {
                if (steamAppidFile.createNewFile()) {
                    String appIdStr = String.valueOf(config.steam_appid);
                    Files.writeString(steamAppidFile.toPath(), appIdStr, StandardCharsets.UTF_8);

                    LOGGER.info("Created steam_appid.txt with content {}",  appIdStr);
                }
            }
            SteamLibraryLoader loader = new SteamLibraryLoaderLwjgl3();

            boolean librariesLoaded = SteamAPI.loadLibraries(loader);

            if (!librariesLoaded) {
                LOGGER.error("Failed to load native libraries for Steam API");
                return;
            }

            SteamAPI.InitResult initResult = SteamAPI.initEx();

            switch (initResult) {
                case OK:
                    LOGGER.info("Steam API initialized successfully");
                    STEAM_STATUS = SteamStatus.STARTED;
                    break;
                case FailedGeneric:
                    LOGGER.error("Steamworks4j failed to initialize");
                    STEAM_STATUS = SteamStatus.FAILED;
                    break;
                case NoSteamClient:
                    LOGGER.error("Steamworks4j could not find the Steam client");
                    STEAM_STATUS = SteamStatus.FAILED;
                    break;
                case VersionMismatch:
                    LOGGER.error("Steamworks4j version mismatch");
                    STEAM_STATUS = SteamStatus.FAILED;
                    break;
            }
        } catch (SteamException e) {
            LOGGER.error("Failed to initialize Steamworks4j", e);
            STEAM_STATUS = SteamStatus.FAILED;
        } catch (IOException e) {
            LOGGER.error("", e);
            STEAM_STATUS = SteamStatus.FAILED;
        }
    }
}
