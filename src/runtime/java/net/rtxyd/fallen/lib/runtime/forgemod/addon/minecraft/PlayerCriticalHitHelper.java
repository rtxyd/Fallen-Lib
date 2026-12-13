package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.Tags;

public class PlayerCriticalHitHelper {
    public static boolean isVanillaCritical(Player player, LivingEntity target, DamageSource source) {
        if (!source.is(DamageTypes.PLAYER_ATTACK)) return false;
        return player.getAttackStrengthScale(0.5F) > 0.9
                && player.fallDistance > 0.0F
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.hasEffect(MobEffects.BLINDNESS)
                && !player.isPassenger()
                && target instanceof LivingEntity
                && !player.isSprinting();
    }
}
