package com.juaanp.villagerxp.mixin;

import com.juaanp.villagerxp.VillagerUtils;
import com.juaanp.villagerxp.config.CommonConfig;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ExperienceOrb.class)
public class ExperienceOrbMixin {
    @Unique private static final String villagerXP$NO_VILLAGER_PICKUP_TAG = "villagerxp:no_villager_pickup";
    @Unique private final CommonConfig villagerXP$config = CommonConfig.getInstance();
    @Unique private final VillagerUtils villagerXP$utils = new VillagerUtils(villagerXP$config);
    @Shadow private int count;

    @Inject(method = "tick", at = @At("HEAD"))
    private void villagerXP$tick(CallbackInfo ci) {
        ExperienceOrb orb = (ExperienceOrb) (Object) this;
        if (!villagerXP$config.isXpOrbsEnabled() || orb.entityTags().contains(villagerXP$NO_VILLAGER_PICKUP_TAG)) {
            return;
        }

        Level level = orb.level();
        double attractRange = villagerXP$config.getOrbAttractRange();
        double pickupRange = villagerXP$config.getOrbPickupRange();
        double orbRangeSqr = attractRange * attractRange;

        Villager nearestVillager = villagerXP$getNearestVillager(orb, level, attractRange);

        if (nearestVillager != null &&
                villagerXP$utils.canLevelUp(nearestVillager) &&
                !villagerXP$utils.unemployed(nearestVillager)) {

            Vec3 directionToVillager = new Vec3(
                    nearestVillager.getX() - orb.getX(),
                    nearestVillager.getY() + (double) nearestVillager.getEyeHeight() / 2.0 - orb.getY(),
                    nearestVillager.getZ() - orb.getZ()
            );

            double distanceToVillagerSqr = directionToVillager.lengthSqr();

            if (distanceToVillagerSqr < orbRangeSqr) {
                double e = 1.0 - Math.sqrt(distanceToVillagerSqr) / attractRange;
                orb.setDeltaMovement(
                        orb.getDeltaMovement().add(
                                directionToVillager.normalize().scale(e * e * 0.1)
                        )
                );

                double pickupRangeSqr = pickupRange * pickupRange;
                if (distanceToVillagerSqr < pickupRangeSqr && !level.isClientSide()) {
                    nearestVillager.take(orb, 1);
                    villagerXP$utils.giveXP(nearestVillager, level, villagerXP$config.getOrbXpMultiplier());

                    --this.count;
                    if (this.count == 0) {
                        orb.discard();
                    }
                }
            }
        }
    }

    @Unique
    private Villager villagerXP$getNearestVillager(ExperienceOrb orb, Level level, double radius) {
        AABB boundingBox = orb.getBoundingBox().inflate(radius);

        List<Villager> nearbyVillagers = level.getEntitiesOfClass(
                Villager.class,
                boundingBox,
                villager -> !villager.isSpectator() && !villager.isDeadOrDying()
        );

        if (nearbyVillagers.isEmpty()) {
            return null;
        }

        return nearbyVillagers.stream()
                .min((v1, v2) -> Double.compare(
                        v1.distanceToSqr(orb),
                        v2.distanceToSqr(orb)
                ))
                .orElse(null);
    }
}