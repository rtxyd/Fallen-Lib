package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.util.ins_attr.AInsAttribute;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public abstract class CooldownAttribute extends AInsAttribute<Long> {

    private final ResourceLocation id;
    protected final int cooldown;

    private CooldownAttribute(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase, float initFinal) {
        super(startTime, modifiers, initBase, initFinal);
        this.id = id;
        this.cooldown = cooldown;
    }

    public boolean is(ResourceLocation id) {
        return this.id.equals(id);
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public static CooldownAttribute of(ResourceLocation id, long startTime, int cooldown) {
        return new Modifiable(id, startTime, cooldown, new HashMap<>(), cooldown, cooldown);
    }

    public static CooldownAttribute ofUnmodifiable(ResourceLocation id, long startTime, int cooldown) {
        return new Unmodifiable(id, startTime, cooldown, Map.of(), -1, -1);
    }

    public long getStartTime() {
        return getInstance();
    }

    public abstract long outputAlt();

    /**
     * use outputAlt
     */
    @Deprecated
    @Override
    public Long output(BiFunction<Long, Float, Long> function) {
        return super.output(function);
    }

    public static class Unmodifiable extends CooldownAttribute {

        private Unmodifiable(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase, float initFinal) {
            super(id, startTime, cooldown, modifiers, initBase, initFinal);
        }

        @Override
        public long outputAlt() {
            return getStartTime() + cooldown;
        }

        @Override
        public Long output(BiFunction<Long, Float, Long> function) {
            return outputAlt();
        }
    }

    public static class Modifiable extends CooldownAttribute {

        private Modifiable(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase, float initFinal) {
            super(id, startTime, cooldown, modifiers, initBase, initFinal);
        }

        @Override
        public long outputAlt() {
            return super.output((a, b) ->  a + b.longValue());
        }

        @Override
        public Long output(BiFunction<Long, Float, Long> function) {
            return outputAlt();
        }
    }
}