package dev.vexutility.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vexutility.json");
    public static boolean highlighterEnabled = false;
    public static int highlighterColor = 0xB66CFF;
    public static float outlineWidth = 2.0F;
    public static boolean autoSwingEnabled = false;
    public static boolean autoCrystalEnabled = false;
    public static int autoCrystalRate = 10;
    public static int uiDimLevel = 2;
    public static boolean starfallEnabled = true;
    public static int starfallDensity = 35;
    public static int cosmeticStyle = 1;
    public static boolean playerLocatorEnabled = false;

    private ModConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) { save(); return; }
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data != null) {
                highlighterEnabled = data.highlighterEnabled;
                highlighterColor = data.highlighterColor & 0xFFFFFF;
                outlineWidth = Math.max(1.0F, Math.min(4.0F, data.outlineWidth));
                autoSwingEnabled = data.autoSwingEnabled;
                autoCrystalEnabled = data.autoCrystalEnabled;
                autoCrystalRate = Math.max(1, Math.min(20, data.autoCrystalRate));
                uiDimLevel = data.uiDimLevel == 0 ? 2 : Math.max(1, Math.min(4, data.uiDimLevel));
                starfallEnabled = data.starfallEnabled;
                starfallDensity = Math.max(0, Math.min(100, data.starfallDensity));
                cosmeticStyle = Math.max(0, Math.min(3, data.cosmeticStyle));
                playerLocatorEnabled = data.playerLocatorEnabled;
            }
        } catch (Exception exception) {
            System.err.println("[VEX Utility] Could not load config: " + exception.getMessage());
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Data data = new Data();
            data.highlighterEnabled = highlighterEnabled;
            data.highlighterColor = highlighterColor;
            data.outlineWidth = outlineWidth;
            data.autoSwingEnabled = autoSwingEnabled;
            data.autoCrystalEnabled = autoCrystalEnabled;
            data.autoCrystalRate = autoCrystalRate;
            data.uiDimLevel = uiDimLevel;
            data.starfallEnabled = starfallEnabled;
            data.starfallDensity = starfallDensity;
            data.cosmeticStyle = cosmeticStyle;
            data.playerLocatorEnabled = playerLocatorEnabled;
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException exception) {
            System.err.println("[VEX Utility] Could not save config: " + exception.getMessage());
        }
    }

    private static final class Data {
        boolean highlighterEnabled = false;
        int highlighterColor = 0xB66CFF;
        float outlineWidth = 2.0F;
        boolean autoSwingEnabled = false;
        boolean autoCrystalEnabled = false;
        int autoCrystalRate = 10;
        int uiDimLevel = 2;
        boolean starfallEnabled = true;
        int starfallDensity = 35;
        int cosmeticStyle = 1;
        boolean playerLocatorEnabled = false;
    }
}
