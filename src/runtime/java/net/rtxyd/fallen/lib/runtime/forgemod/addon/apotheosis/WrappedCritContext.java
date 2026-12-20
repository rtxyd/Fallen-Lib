package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis;

import net.minecraft.world.damagesource.DamageSource;

public final class WrappedCritContext {
    private final ApothCritContext ctx;

    public WrappedCritContext(ApothCritContext ctx) {
        this.ctx = ctx;
    }

    public void enableCritFor(DamageSource source) {
        ctx.enableCritFor(source);
    }

    public void disableCritFor(DamageSource source) {
        ctx.disableCritFor(source);
    }

    public boolean isEnableCrit(DamageSource source) {
        return ctx.isEnableCrit(source);
    }

    public int getIteration() {
        return ctx.getIteration();
    }

    public boolean hasVanillaCrit() {
        return ctx.hasVanillaCrit();
    }
}
