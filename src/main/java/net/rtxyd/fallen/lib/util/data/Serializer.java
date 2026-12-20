package net.rtxyd.fallen.lib.util.data;

import java.util.function.Function;

public record Serializer<I, K>(K key, Function<I, Object> objectFunction) implements Writer<I, Object> {
    @Override
    public Object write(I value) {
        return objectFunction.apply(value);
    }
}
