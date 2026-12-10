package com.juaanp.villagerxp.client;

import com.juaanp.villagerxp.Constants;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = Constants.MOD_ID, dist = Dist.CLIENT)
public class VillagerXPNeoForgeClient {

    public VillagerXPNeoForgeClient(ModContainer modContainer) {
        modContainer.registerExtensionPoint(
                IConfigScreenFactory.class,
                (container, parent) -> new ConfigScreenBase(parent, Minecraft.getInstance().options)
        );
    }
}