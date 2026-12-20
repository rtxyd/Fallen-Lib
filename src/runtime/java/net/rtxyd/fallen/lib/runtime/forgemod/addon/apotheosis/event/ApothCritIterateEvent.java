package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;

public class ApothCritIterateEvent extends Event {
    private final LivingEntity attacker;
    private final DamageSource source;
    private final LivingEntity target;
    private final float originalCritMult;
    private float multiplier;
    private final WrappedCritContext context;

    public ApothCritIterateEvent(LivingEntity attacker, DamageSource source, LivingEntity target, float originalCritMult, WrappedCritContext context) {
        this.attacker = attacker;
        this.source = source;
        this.target = target;
        this.originalCritMult = originalCritMult;
        this.multiplier = originalCritMult;
        this.context = context;
    }

    public WrappedCritContext getContext() {
        return context;
    }

    public int getIteration() {
        return context.getIteration();
    }

    public boolean isRecurseCrit(DamageSource source) {
        return context.isEnableCrit(source);
    }

    public void enableRecurseCritFor(DamageSource source) {
        context.enableCritFor(source);
    }

    public void disableRecurseCritFor(DamageSource source) {
        context.disableCritFor(source);
    }

    public boolean hasVanillaCrit() {
        return context.hasVanillaCrit();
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

    public float getOriginalCritMult() {
        return originalCritMult;
    }

    public float getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(float value) {
        multiplier = value;
    }
}
