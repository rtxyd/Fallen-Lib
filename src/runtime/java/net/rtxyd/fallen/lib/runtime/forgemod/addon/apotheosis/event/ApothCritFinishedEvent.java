package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;

public class ApothCritFinishedEvent extends Event {

    private final LivingEntity attacker;
    private final DamageSource source;
    private final LivingEntity target;
    private final float originalDamage;
    private float damage;
    private final WrappedCritContext context;

    public ApothCritFinishedEvent(LivingEntity attacker, DamageSource source, LivingEntity target, float originalDamage, WrappedCritContext context) {
        this.attacker = attacker;
        this.source = source;
        this.target = target;
        this.originalDamage = originalDamage;
        this.damage = originalDamage;
        this.context = context;
    }

    public WrappedCritContext getContext() {
        return context;
    }

    public int getFinalIteration() {
        return context.getIteration();
    }

    public boolean isRecurseCrit(DamageSource source) {
        return context.isEnableCrit(source);
    }

    public boolean hasVanillaCrit() {
        return context.hasVanillaCrit();
    }

    public void enableRecurseCritFor(DamageSource source) {
        context.enableCritFor(source);
    }

    public void disableRecurseCritFor(DamageSource source) {
        context.disableCritFor(source);
    }

    public LivingEntity getTarget() {
        return target;
    }

    public DamageSource getSource() {
        return source;
    }

    public LivingEntity getAttacker() {
        return attacker;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float value) {
        damage = value;
    }
}
