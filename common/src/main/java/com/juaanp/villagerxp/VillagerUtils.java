package com.juaanp.villagerxp;

import com.juaanp.villagerxp.access.VillagerAccessor;
import com.juaanp.villagerxp.config.CommonConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import java.util.Random;

public class VillagerUtils {
    private static final int[] NEXT_LEVEL_XP_THRESHOLDS = new int[]{0, 10, 70, 150, 250};
    private final CommonConfig config;

    public VillagerUtils(CommonConfig config) {
        this.config = config;
    }

    public void giveXP(Villager villager, Level level) {
        giveXP(villager, level, 1.0F);
    }

    public void giveXP(Villager villager, Level level, float multiplier) {
        Random random = villager.getRandom();

        villager.setVillagerXp((int) (villager.getVillagerXp() + config.getXpAmount() * multiplier));
        playSound(villager, random);

        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel) level;
            spawnXPParticles(villager, serverLevel, random);
            villager.playCelebrateSound();

            if (shouldLevelUp(villager)) {
                levelUp(villager);
                spawnLevelUpParticles(villager);
            }
        }
    }

    public boolean shouldLevelUp(Villager villager) {
        int i = villager.getVillagerData().getLevel();
        return VillagerData.canLevelUp(i) && villager.getVillagerXp() >= VillagerData.getMaxXpPerLevel(i);
    }

    public boolean canLevelUp(Villager villager) {
        int i = villager.getVillagerData().getLevel();
        return VillagerData.canLevelUp(i);
    }

    public void levelUp(Villager villager) {
        if (villager instanceof VillagerAccessor) {
            VillagerAccessor accessor = (VillagerAccessor) villager;
            accessor.invokeIncreaseMerchantCareer();
            resetLevelXP(villager, villager.getVillagerData().getLevel());
            resendOffersToTradingPlayer(villager);
        }
    }

    private void resendOffersToTradingPlayer(Villager villager) {
        Player tradingPlayer = villager.getTradingPlayer();
        MerchantOffers offers = villager.getOffers();
        if (tradingPlayer != null && !offers.isEmpty()) {
            tradingPlayer.sendMerchantOffers(
                    tradingPlayer.containerMenu.containerId,
                    offers,
                    villager.getVillagerData().getLevel(),
                    villager.getVillagerXp(),
                    villager.showProgressBar(),
                    villager.canRestock()
            );
        }
    }

    public void resetLevelXP(Villager villager, int level) {
        int minXp = (level >= 1 && level <= NEXT_LEVEL_XP_THRESHOLDS.length)
                ? NEXT_LEVEL_XP_THRESHOLDS[level - 1]
                : 0;
        villager.setVillagerXp(minXp);
    }

    public boolean unemployed(Villager villager) {
        return villager.getVillagerData().getProfession() == VillagerProfession.NONE;
    }

    public void spawnLevelUpParticles(Villager villager) {
        villager.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 0));
    }

    public void spawnXPParticles(Villager villager, ServerLevel serverLevel, Random random) {
        for (int i = 0; i < 5; ++i) {
            double dx = random.nextGaussian() * 0.02;
            double dy = random.nextGaussian() * 0.02;
            double dz = random.nextGaussian() * 0.02;
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    villager.getRandomX(1.0),
                    villager.getRandomY() + 0.5,
                    villager.getRandomZ(1.0),
                    1,
                    dx, dy, dz,
                    0
            );
        }
    }

    public void playSound(Villager villager, Random random) {
        villager.playSound(
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                0.1F,
                (random.nextFloat() - random.nextFloat()) * 0.35F + 0.9F
        );
    }
}