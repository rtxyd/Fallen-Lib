package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.rtxyd.fallen.lib.util.ins_attr.AttrCalc;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

public class CooldownPostCalc {
    private final AttrCalc<Long> calc;
    private final CooldownAttribute attribute;
    private int priority = Integer.MIN_VALUE;
    public CooldownPostCalc(AttrCalc<Long> calc, CooldownAttribute attribute) {
        this.calc = calc;
        this.attribute = attribute;
    }

    public void init(long remaining) {
        if (remaining <= 0) {
            throw new IllegalStateException("Illegal remaining: " + remaining);
        }
        calc.calc(new InsAttributeModifier(InsAttributeModifier.Type.SET_INITIAL, InsAttributeModifier.Lifetime.NORMAL, ++priority, "dummy", remaining));
    }

    public CooldownAttribute getAttribute() {
        return attribute;
    }

    public void calc(InsAttributeModifier modifier) {
        calc.calc(modifier);
    }

    public long getResult() {
        return calc.computeFinal().output((a, b) -> a + b.longValue());
    }

    public boolean isInitialized() {
        return calc.hasSetInitial();
    }

    public void reset() {
        calc.reset();
    }

    public AttrCalc<Long> snapshotCalc() {
        return calc.copy(attribute.getStartTime());
    }
}
