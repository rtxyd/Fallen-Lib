package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;

public class ApothCritStartEvent extends Event implements ICancellableEvent {
    private final LivingEntity attacker;
    private final DamageSource source;
    private final LivingEntity target;
    private WrappedCritContext wrapped;

    public ApothCritStartEvent(LivingEntity attacker, DamageSource source, LivingEntity target, WrappedCritContext context) {
        this.attacker = attacker;
        this.source = source;
        this.target = target;
        this.wrapped = context;
    }

    public boolean isCouldCrit(DamageSource source) {
        return wrapped.isEnableCrit(source);
    }

    public void enableCritFor(DamageSource source) {
        wrapped.enableCritFor(source);
    }

    public void disableCritFor(DamageSource source) {
        wrapped.disableCritFor(source);
    }

    public WrappedCritContext getContext() {
        return wrapped;
    }

    public boolean hasVanillaCrit() {
        return wrapped.hasVanillaCrit();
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
}
