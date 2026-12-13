package net.rtxyd.fallen.lib.runtime.forgemod.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.conditions.ConditionalOps;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown.CooldownAttribute;
import net.rtxyd.fallen.lib.util.data.IDataConverter;
import net.rtxyd.fallen.lib.util.ins_attr.AInsAttribute;
import net.rtxyd.fallen.lib.util.ins_attr.AttrCalc;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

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
            IDataConverter<T> converter = new DynamicOpsConverter<>(ops);

            return ops.getMap(input).flatMap(mapLike -> {
                Map<String, T> map = new HashMap<>();

                try {
                    mapLike.entries().forEach(pair -> map.put(converter.getString(pair.getFirst()), pair.getSecond()));
                    AttrCalc<Long> calc = AttrCalc.deserialize(map, converter, converter::getLong);
                    return DataResult.success(Pair.of(calc, input));
                } catch (Exception e) {
                    return DataResult.error(() -> "Failed to deserialize AttrCalc: " + e);
                }
            });
        }

        @Override
        public <T> DataResult<T> encode(AttrCalc<Long> input, DynamicOps<T> ops, T prefix) {
            IDataConverter<T> converter = new DynamicOpsConverter<>(ops);
            RecordBuilder<T> builder = ops.mapBuilder();

            input.serialize(converter, converter::createLong).forEach(builder::add);
            return builder.build(prefix);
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
