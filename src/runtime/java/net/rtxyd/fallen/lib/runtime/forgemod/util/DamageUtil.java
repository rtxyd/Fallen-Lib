package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Predicate;

public class DamageUtil {

    private static boolean noRecurse = false;

    public static void addDamageType(DamageSource source, TagKey<DamageType> damageType) {
        ((IExtraDamageTags) source).fallen_lib$addTag(damageType);
    }

    public static int replaceInvulTime(LivingEntity target, int value) {
        int time = target.invulnerableTime;
        target.invulnerableTime = value;
        return time;
    }

    public static boolean hurtNoRecurse(DamageSource source, LivingEntity target, float damage) {
        return hurtNoRecurse(source, target, damage, null);
    }

    public static boolean hurtNoRecurse(DamageSource source, LivingEntity target, float damage, Predicate<LivingEntity> preProcess) {
        if (!GameLifecycleHelper.isRunOnServerThread()) return false;
        if (noRecurse) return false;
        if (preProcess != null && !preProcess.test(target)) return false;
        int time = replaceInvulTime(target, 0);
        target.hurt(source, damage);
        target.invulnerableTime = time;
        noRecurse = false;
        return true;
    }
}
