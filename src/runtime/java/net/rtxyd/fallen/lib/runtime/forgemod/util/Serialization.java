package net.rtxyd.fallen.lib.runtime.forgemod.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.rtxyd.fallen.lib.util.ins_attr.AttrCalc;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.LongStream;

public class Serialization {
    public static final EnumCodec<InsAttributeModifier.Type> TYPE_ENUM_CODEC = new EnumCodec<>(InsAttributeModifier.Type.class);
    public static final EnumCodec<InsAttributeModifier.Lifetime> LIFETIME_ENUM_CODEC = new EnumCodec<>(InsAttributeModifier.Lifetime.class);
    public static final Codec<InsAttributeModifier> INSATTR_MODIFIER_CODEC = RecordCodecBuilder.create(inst -> {
        return inst.group(
                TYPE_ENUM_CODEC.fieldOf("type").forGetter(a -> a.type()),
                LIFETIME_ENUM_CODEC.fieldOf("lifetime").forGetter(a -> a.lifetime()),
                Codec.INT.fieldOf("priority").forGetter(a -> a.priority()),
                Codec.STRING.fieldOf("name").forGetter(a -> a.name()),
                Codec.FLOAT.fieldOf("value").forGetter(a -> a.value())
        ).apply(inst, InsAttributeModifier::new);
    });
    public static final Codec<Map<String, InsAttributeModifier>> MODIFIER_MAP_CODEC = Codec.unboundedMap(Codec.STRING, INSATTR_MODIFIER_CODEC);
    public static final Codec<AttrCalc<Long>> LONG_CALC_CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<AttrCalc<Long>, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getLongStream(input).flatMap(stream -> {
                long[] values = stream.toArray();
                if (values.length != AttrCalc.Snapshot.DATA_LENGTH + 1) {
                    return DataResult.error(() -> "Invalid AttrCalc data length: " + values.length);
                }
                return DataResult.success(AttrCalc.fromSnapshot(values[0], new AttrCalc.Snapshot(Arrays.copyOfRange(values, 1, 8))));
            }).map(value -> Pair.of(value, ops.empty()));
        }

        @Override
        public <T> DataResult<T> encode(AttrCalc<Long> input, DynamicOps<T> ops, T prefix) {
            long[] data = input.toSnapshot().data();
            return DataResult.success(ops.createLongList(LongStream.concat(
                                    LongStream.of(input.getInstance()),
                                    Arrays.stream(data))));
        }
    };

    public static boolean isNotNullOrIsJsonObj(JsonElement element, ResourceLocation id, String path, Logger logger) {
        if (element == null) {
            logger.error("Null JSON: {} in {}", id, path);
            return false;
        }
        if (!element.isJsonObject()) {
            logger.error("Root is not JSON object: {} in {}", id, path);
            return false;
        }
        return true;
    }
    public static boolean checkEmptyJsonObjAndLog(JsonObject json, ResourceLocation id, String path, Logger logger) {
        if (json.entrySet().isEmpty()) {
            logger.error("Empty JSON object: {} in {}", id, path);
            return false;
        }
        return true;
    }

    public static boolean checkConditions(JsonObject json, ResourceLocation id, String path, Logger logger, ConditionalOps<JsonElement> ops) {
        if (ICondition.conditionsMatched(ops, json)) {
            return true;
        }
        logger.trace("Conditions not met: {} in {}", id, path);
        return false;
    }
}
