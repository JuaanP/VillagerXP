package com.juaanp.villagerxp;

import com.juaanp.villagerxp.config.CommonConfig;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EventHandlerForge {
    private static final VillagerEventHandler handler = new VillagerEventHandler(CommonConfig.getInstance());

    @SubscribeEvent
    public void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Villager) {
            Villager villager = (Villager) event.getTarget();
            InteractionResult result = handler.handleVillagerInteraction(
                    event.getPlayer(),
                    event.getWorld(),
                    event.getPlayer().getItemInHand(event.getHand()),
                    villager
            );

            if (result != InteractionResult.PASS) {
                event.setCanceled(true);
                event.setCancellationResult(result);
            }
        }
    }
}