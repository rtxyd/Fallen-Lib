package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.util.ins_attr.AInsAttribute;
import net.rtxyd.fallen.lib.util.ins_attr.AttrCalc;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public abstract class CooldownAttribute extends AInsAttribute<Long> {

    private final ResourceLocation id;
    private final CooldownPostCalc postCalc;
    protected final int cooldown;

    private CooldownAttribute(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase) {
        super(startTime, modifiers, initBase);
        this.id = id;
        this.cooldown = cooldown;
        this.postCalc = createPostCalc(startTime, initBase);
    }

    protected CooldownPostCalc createPostCalc(long startTime, float initBase) {
        return new CooldownPostCalc(new AttrCalc<>(startTime, initBase), this);
    }

    public boolean is(ResourceLocation id) {
        return this.id.equals(id);
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public static CooldownAttribute of(ResourceLocation id, long startTime, int cooldown) {
        return new Modifiable(id, startTime, cooldown, new HashMap<>(), cooldown);
    }

    public void commitPostCalc(InsAttributeModifier modifier) {
        postCalc.calc(modifier);
    }

    public void initPostCalc(long remaining) {
        postCalc.init(remaining);
    }

    public long postOutputAndCheckReset(long gameTime) {
        long result = postCalc.getResult();
        if (gameTime >= result) {
            postCalc.reset();
        }
        return result;
    }

    public static CooldownAttribute ofUnmodifiable(ResourceLocation id, long startTime, int cooldown) {
        return new Unmodifiable(id, startTime, cooldown, Map.of(), -1);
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
        throw new UnsupportedOperationException();
    }

    public static final class Unmodifiable extends CooldownAttribute {

        private Unmodifiable(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase) {
            super(id, startTime, cooldown, modifiers, initBase);
        }

        @Override
        protected CooldownPostCalc createPostCalc(long startTime, float initBase) {
            return null;
        }

        @Override
        public long outputAlt() {
            return getStartTime() + cooldown;
        }

        @Override
        public void initPostCalc(long remaining) {}

        @Override
        public long postOutputAndCheckReset(long gameTime) {
            return getStartTime() + cooldown;
        }

        @Override
        public void commitPostCalc(InsAttributeModifier modifier) {}

        /**
         * use outputAlt
         */
        @Deprecated
        @Override
        public Long output(BiFunction<Long, Float, Long> function) {
            throw new UnsupportedOperationException();
        }
    }

    public static final class Modifiable extends CooldownAttribute {

        private Modifiable(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase) {
            super(id, startTime, cooldown, modifiers, initBase);
        }

        @Override
        public long outputAlt() {
            return super.output((a, b) ->  a + b.longValue());
        }

        /**
         * use outputAlt
         */
        @Deprecated
        @Override
        public Long output(BiFunction<Long, Float, Long> function) {
            throw new UnsupportedOperationException();
        }
    }
}