package com.juaanp.villagerxp.platform;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.juaanp.villagerxp.Constants;
import com.juaanp.villagerxp.config.CommonConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class FabricPlatformHelper implements IPlatformHelper {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve(Constants.MOD_ID + ".json").toFile();

    @Override
    public String getPlatformName() {
        return "Fabric";
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return FabricLoader.getInstance().isDevelopmentEnvironment();
    }

    @Override
    public void loadConfig() {
        try {
            if (CONFIG_FILE.exists()) {
                try (FileReader reader = new FileReader(CONFIG_FILE)) {
                    ConfigData config = GSON.fromJson(reader, ConfigData.class);
                    if (config != null) {
                        applyConfig(config);
                    } else {
                        saveConfig();
                    }
                }
            } else {
                saveConfig();
            }
        } catch (IOException | JsonParseException e) {
            Constants.LOG.error("Failed to load VillagerXP config, regenerating defaults", e);
            saveConfig();
        }
    }

    @Override
    public void saveConfig() {
        try {
            File parent = CONFIG_FILE.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                ConfigData config = createConfigData();
                GSON.toJson(config, writer);
            }
        } catch (IOException e) {
            Constants.LOG.error("Failed to save VillagerXP config", e);
        }
    }

    private void applyConfig(ConfigData config) {
        CommonConfig common = CommonConfig.getInstance();
        common.setXpAmount(config.xpAmount);
        common.setXpBottlesEnabled(config.enableXpBottles);
        common.setXpOrbsEnabled(config.enableXpOrbs);
        common.setRequiresCrouching(config.requiresCrouching);
        common.setBottleXpMultiplier(config.bottleXpMultiplier);
        common.setOrbXpMultiplier(config.orbXpMultiplier);
        common.setOrbRanges(config.orbPickupRange, config.orbAttractRange);
        common.setLevelsPerBottle(config.levelsPerBottle);
    }

    private ConfigData createConfigData() {
        ConfigData config = new ConfigData();
        CommonConfig common = CommonConfig.getInstance();
        config.xpAmount = common.getXpAmount();
        config.enableXpBottles = common.isXpBottlesEnabled();
        config.enableXpOrbs = common.isXpOrbsEnabled();
        config.requiresCrouching = common.requiresCrouching();
        config.bottleXpMultiplier = common.getBottleXpMultiplier();
        config.orbXpMultiplier = common.getOrbXpMultiplier();
        config.orbAttractRange = common.getOrbAttractRange();
        config.orbPickupRange = common.getOrbPickupRange();
        config.levelsPerBottle = common.getLevelsPerBottle();
        return config;
    }

    private static class ConfigData {
        int xpAmount = CommonConfig.getDefaultXpAmount();
        boolean enableXpBottles = CommonConfig.getDefaultXpBottlesEnabled();
        boolean enableXpOrbs = CommonConfig.getDefaultXpOrbsEnabled();
        boolean requiresCrouching = CommonConfig.getDefaultRequiresCrouching();
        float bottleXpMultiplier = CommonConfig.getDefaultBottleXpMultiplier();
        float orbXpMultiplier = CommonConfig.getDefaultOrbXpMultiplier();
        double orbAttractRange = CommonConfig.getDefaultOrbAttractRange();
        double orbPickupRange = CommonConfig.getDefaultOrbPickupRange();
        int levelsPerBottle = CommonConfig.getDefaultLevelsPerBottle();
    }
}