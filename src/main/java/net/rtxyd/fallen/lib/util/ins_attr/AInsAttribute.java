package net.rtxyd.fallen.lib.util.ins_attr;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public abstract class AInsAttribute<I> {
    private Map<String, InsAttributeModifier> modifiers;
    private final AttrCalc<I> attrCalc;

    public AInsAttribute(I instance, Map<String, InsAttributeModifier> modifiers, float initBase) {
        this.modifiers = modifiers;
        this.attrCalc = new AttrCalc<>(instance, initBase);
    }

    protected void resetCalc() {
        attrCalc.reset();
    }

    public final void addModifier(InsAttributeModifier modifier) {
        modifiers.put(modifier.name(), modifier);
    }

    public final InsAttributeModifier removeModifier(String name) {
        return modifiers.remove(name);
    }

    public final Map<String, InsAttributeModifier> getModifiers() {
        return Collections.unmodifiableMap(modifiers);
    }

    protected final void clearModifier() {
        modifiers = new HashMap<>();
    }

    protected final I getInstance() {
        return attrCalc.getInstance();
    }
    public final float getInitBase() {
        return attrCalc.getInitBase();
    }

    protected final void calc(InsAttributeModifier modifier) {
        attrCalc.calc(modifier);
    }

    public I output(BiFunction<I, Float, I> function) {
        try {
            modifiers.values().removeIf(a -> {
                this.calc(a);
                return a.lifetime() == InsAttributeModifier.Lifetime.INSTANTANEOUS;
            });
            return attrCalc.computeFinal().output(function);
        } finally {
            resetCalc();
        }
    }

    public boolean hasSetBase() {
        return attrCalc.hasSetBase();
    }

    public boolean hasSetFinal() {
        return attrCalc.hasSetFinal();
    }

    public boolean hasSetInitial() {
        return attrCalc.hasSetInitial();
    }
}