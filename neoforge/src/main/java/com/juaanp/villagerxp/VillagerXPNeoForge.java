package com.juaanp.villagerxp;

import com.juaanp.villagerxp.config.ConfigHelper;
import com.juaanp.villagerxp.platform.NeoForgePlatformHelper;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;

@Mod(Constants.MOD_ID)
public class VillagerXPNeoForge {
    private static final Logger LOGGER = LogUtils.getLogger();

    public VillagerXPNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::onConfigLoad);
        modEventBus.addListener(this::onConfigReload);

        NeoForge.EVENT_BUS.register(new EventHandlerNeoForge());
        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.LOCAL, NeoForgePlatformHelper.SPEC);

        CommonClass.init();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("VillagerXP initializing...");
    }

    private void onConfigLoad(final ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == NeoForgePlatformHelper.SPEC) {
            ConfigHelper.reload();
        }
    }

    private void onConfigReload(final ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() == NeoForgePlatformHelper.SPEC) {
            ConfigHelper.reload();
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("VillagerXP server starting...");
    }
}