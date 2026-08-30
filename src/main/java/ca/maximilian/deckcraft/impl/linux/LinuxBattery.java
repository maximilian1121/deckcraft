package ca.maximilian.deckcraft.impl.linux;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class LinuxBattery {
    private static final Path POWER_SUPPLY_ROOT_PATH = Path.of("/sys/class/power_supply/");

    private static final long CACHE_DURATION_MS = 2500;

    private final Path capacityPath;
    private final Path statusPath;
    private int cachedBatteryLevel = -1;
    private BatteryStatus cachedBatteryStatus = BatteryStatus.UNKNOWN;
    private long lastReadLevelTimeMs = 0;
    private long lastReadStatusTimeMs = 0;

    public LinuxBattery(String battery) {
        Path batteryPath = POWER_SUPPLY_ROOT_PATH.resolve(battery);

        if (!Files.exists(batteryPath)) {
            throw new IllegalArgumentException("Battery path does not exist: " + batteryPath);
        }

        this.capacityPath = batteryPath.resolve("capacity");
        this.statusPath = batteryPath.resolve("status");

        updateBatteryLevel();
    }

    public int getBatteryLevel() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastReadLevelTimeMs >= CACHE_DURATION_MS) {
            updateBatteryLevel();
            lastReadLevelTimeMs = currentTime;
        }

        return cachedBatteryLevel;
    }

    public BatteryStatus getBatteryStatus() {
        long currentTime = System.currentTimeMillis();

        if (currentTime - lastReadStatusTimeMs >= CACHE_DURATION_MS) {
            updateBatteryStatus();
            lastReadStatusTimeMs = currentTime;
        }

        return cachedBatteryStatus;
    }

    private void updateBatteryLevel() {
        try {
            String content = Files.readString(capacityPath).trim();
            this.cachedBatteryLevel = Integer.parseInt(content);
        } catch (IOException | NumberFormatException handledException) {
            System.err.println("Error reading battery level: " + handledException.getMessage());
        }
    }

    private void updateBatteryStatus() {
        try {
            String content = Files.readString(statusPath).trim();
            cachedBatteryStatus = BatteryStatus.fromString(content);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
