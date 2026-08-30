package ca.maximilian.deckcraft.impl.linux;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class BatteryUtils {
    private static final String POWER_SUPPLY_PATH = "/sys/class/power_supply";

    public static List<String> listBatteries() {
        List<String> batteries = new ArrayList<>();
        File powerSupplyDir = new File(POWER_SUPPLY_PATH);

        if (!powerSupplyDir.exists() || !powerSupplyDir.isDirectory()) {
            return batteries;
        }

        File[] supplies = powerSupplyDir.listFiles();
        if (supplies == null) {
            return batteries;
        }

        for (File supply : supplies) {
            File typeFile = new File(supply, "type");
            if (typeFile.exists() && typeFile.isFile()) {
                try {
                    // Read the power supply type (e.g., "Battery", "Mains", "USB")
                    String type = Files.readString(typeFile.toPath()).trim();

                    if ("Battery".equalsIgnoreCase(type)) {
                        batteries.add(supply.getName());
                    }
                } catch (IOException e) {
                    // Handle or log standard permission/read issues quietly
                }
            }
        }

        return batteries;
    }
}
