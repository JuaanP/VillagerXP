package com.juaanp.villagerxp.mixin;

import com.juaanp.villagerxp.access.VillagerAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Villager.class)
public abstract class VillagerMixin implements VillagerAccessor {

    @Unique
    private static final String villagerXP$NO_VILLAGER_PICKUP_TAG = "villagerxp:no_villager_pickup";

    @Invoker(value = "increaseMerchantCareer")
    public abstract void invokeIncreaseMerchantCareer();

    @Invoker(value = "resendOffersToTradingPlayer")
    public abstract void invokeResendOffersToTradingPlayer();

    @ModifyArg(
            method = "rewardTradeXp",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"
            ),
            index = 0
    )
    private Entity villagerXP$tagTradeOrb(Entity entity) {
        if (entity instanceof ExperienceOrb orb) {
            orb.addTag(villagerXP$NO_VILLAGER_PICKUP_TAG);
        }
        return entity;
    }
}