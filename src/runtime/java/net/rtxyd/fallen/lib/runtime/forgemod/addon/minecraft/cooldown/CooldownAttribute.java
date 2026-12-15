package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apothic_attributes.api.CooldownTracker;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Serialization;
import net.rtxyd.fallen.lib.util.ins_attr.AInsAttribute;
import net.rtxyd.fallen.lib.util.ins_attr.AttrCalc;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

public abstract class CooldownAttribute extends AInsAttribute<Long> {

    public static final Codec<CooldownAttribute> CODEC = RecordCodecBuilder.create(inst -> {
        return inst.group(
                Codec.INT.fieldOf("type").forGetter(a -> !(a instanceof Unmodifiable) ? 1 : 0),
                ResourceLocation.CODEC.fieldOf("id").forGetter(a -> a.id),
                Codec.LONG.fieldOf("start_time").forGetter(CooldownAttribute::getStartTime),
                Codec.INT.fieldOf("cooldown").forGetter(a -> a.cooldown),
                Codec.FLOAT.fieldOf("init_base").forGetter(AInsAttribute::getInitBase),
                Serialization.LONG_CALC_CODEC.fieldOf("calc").forGetter(CooldownAttribute::snapshotCalc)
        ).apply(inst, (a, b, c, d, f, g) -> {
            return switch (a) {
                case 1 -> {
                    yield new Modifiable(b, c, d, new HashMap<>(), f, g);
                }
                case 0 -> {
                    yield ofUnmodifiable(b, c, d);
                }
                default -> throw new IllegalStateException("Unexpected value: " + a);
            };
        });
    });
    private final ResourceLocation id;
    private final CooldownPostCalc postCalc;
    protected final int cooldown;

    private CooldownAttribute(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase, AttrCalc<Long> calc) {
        super(startTime, modifiers, initBase);
        this.id = id;
        this.cooldown = cooldown;
        this.postCalc = new CooldownPostCalc(calc, this);;
    }

    protected CooldownPostCalc createPostCalc(long startTime, float initBase) {
        return new CooldownPostCalc(new AttrCalc<>(startTime, initBase), this);
    }

    public AttrCalc<Long> snapshotCalc() {
        return this.postCalc.snapshotCalc();
    }

    public boolean is(ResourceLocation id) {
        return this.id.equals(id);
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public static CooldownAttribute of(ResourceLocation id, long startTime, int cooldown) {
        return new Modifiable(id, startTime, cooldown, new HashMap<>(), cooldown, new AttrCalc<>(startTime, cooldown));
    }

    public void commitPostCalc(InsAttributeModifier modifier) {
        postCalc.calc(modifier);
    }

    public void initPostCalc(long remaining) {
        postCalc.init(remaining);
    }

    public long postOutputAndCheckReset(long gameTime) {
        long end = postCalc.getResult();
        if (gameTime >= end) {
            postCalc.reset();
        }
        return end;
    }

    public static CooldownAttribute ofUnmodifiable(ResourceLocation id, long startTime, int cooldown) {
        return new Unmodifiable(id, startTime, cooldown, Map.of(), -1, null);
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

        private Unmodifiable(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase, AttrCalc<Long> calc) {
            super(id, startTime, cooldown, modifiers, initBase, calc);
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

        private Modifiable(@NotNull ResourceLocation id, long startTime, int cooldown, Map<String, InsAttributeModifier> modifiers, float initBase, AttrCalc<Long> calc) {
            super(id, startTime, cooldown, modifiers, initBase, calc);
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