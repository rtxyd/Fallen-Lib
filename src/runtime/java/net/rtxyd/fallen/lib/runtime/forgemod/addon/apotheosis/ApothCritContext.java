package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis;

import dev.shadowsoffire.apotheosis.util.DamageSourceExtension;
import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import net.minecraft.world.damagesource.DamageSource;

public final class ApothCritContext {
    private int iteration;
    private boolean hasVanillaCrit;
    private WrappedCritContext wrapped = null;

    private ApothCritContext(int iteration, boolean hasVanillaCrit) {
        this.iteration = iteration;
        this.hasVanillaCrit = hasVanillaCrit;
    }

    public static ApothCritContext create() {
        return new ApothCritContext(0, false);
    }

    public void enableCritFor(DamageSource source) {
        ((DamageSourceExtension) source).removeTag(ALObjects.Tags.CANNOT_CRITICALLY_STRIKE);
    }

    public void disableCritFor(DamageSource source) {
        ((DamageSourceExtension) source).addTag(ALObjects.Tags.CANNOT_CRITICALLY_STRIKE);
    }

    public int getIteration() {
        return iteration;
    }

    public boolean isEnableCrit(DamageSource source) {
        return !source.is(ALObjects.Tags.CANNOT_CRITICALLY_STRIKE);
    }

    public boolean hasVanillaCrit() {
        return hasVanillaCrit;
    }

    public void addVanillaCrit() {
        hasVanillaCrit = true;
    }

    public void nextIteration() {
        iteration++;
    }

    public WrappedCritContext wrap() {
        if (this.wrapped == null) {
            this.wrapped = new WrappedCritContext(this);
        }
        return this.wrapped;
    }
}
