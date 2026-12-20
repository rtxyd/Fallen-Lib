package net.rtxyd.fallen.lib.util.data;

import java.util.Map;
import java.util.function.Function;

public record Deserializer<K>(Function<Map<K, Object>, Object> mapFunction) implements Reader<Map<K, Object>, Object> {
    @Override
    public Object read(Map<K, Object> data) {
        return mapFunction.apply(data);
    }
}
