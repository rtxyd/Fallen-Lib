package net.rtxyd.fallen.lib.util.ins_attr;

/**
 * Priority used only by SET_INITIAL, SET_BASE and SET_FINAL.
 * Higher priority overrides lower priority.
 * Modifiers with equal priority use the maximum value.
 * Ignored by all other modifier types.
 */
public record InsAttributeModifier(Type type, Lifetime lifetime, int priority, String name, float value) {
    public static final InsAttributeModifier EMPTY = new InsAttributeModifier(Type.NONE, Lifetime.INSTANTANEOUS, Integer.MIN_VALUE, "none", 0);

    public InsAttributeModifier(Type type, Lifetime lifetime, String name, float value) {
        this(type, lifetime, Integer.MIN_VALUE, name, value);
    }

    public InsAttributeModifier(Type type, String name, float value) {
        this(type, Lifetime.NORMAL, Integer.MIN_VALUE, name, value);
    }

    public boolean isEmpty() {
        return type == Type.NONE;
    }

    public InsAttributeModifier withLifetime(Lifetime lifetime) {
        return new InsAttributeModifier(type, lifetime, priority, name, value);
    }

    public static enum Type {
        NONE,
        SET_INITIAL,
        ADD_MULTIPLIED_BASE,
        ADD_BASE,
        SET_BASE,
        ADD_MULTIPLIED_FINAL,
        ADD_FINAL,
        SET_FINAL
    }

    public static enum Lifetime {
        INSTANTANEOUS,
        NORMAL
    }
}
