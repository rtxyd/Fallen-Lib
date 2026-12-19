package net.rtxyd.fallen.lib.runtime.forgemod.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;

public class EnumCodec<T extends Enum<T>> implements Codec<T> {
    private final Class<T> tClass;

    public EnumCodec(Class<T> tClass) {
        this.tClass = tClass;
    }

    public static <T extends Enum<T>> EnumCodec<T> of(Class<T> tClass) {
        return new EnumCodec<>(tClass);
    }

    @Override
    public <T1> DataResult<Pair<T, T1>> decode(DynamicOps<T1> ops, T1 input) {
        return ops.getStringValue(input).flatMap(name -> {
            try {
                return DataResult.success(Pair.of(Enum.valueOf(tClass, name), input));
            } catch (IllegalArgumentException e) {
                return DataResult.error(() -> "Unknown enum constant '" + name + "' in " + tClass.getName());
            }
        });
    }

    @Override
    public <T1> DataResult<T1> encode(T input, DynamicOps<T1> ops, T1 prefix) {
        return ops.mergeToPrimitive(prefix, ops.createString(input.name()));
    }
}
