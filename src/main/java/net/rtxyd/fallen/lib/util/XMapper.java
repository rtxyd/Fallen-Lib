package net.rtxyd.fallen.lib.util;

import net.rtxyd.fallen.lib.util.call.CtorAny;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class XMapper<K, I> {
    private final List<Function<Map<K, Object>, Object>> deserializer;
    private final Map<K, Supplier<Object>> serializer;
    private final CtorAny<I> instantiator;

    public XMapper(List<Function<Map<K, Object>, Object>> deserializer, Map<K, Supplier<Object>> serializer, CtorAny<I> instantiator) {
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.instantiator = instantiator;
    }

    public Map<K, Object> serialize() {
        Map<K, Object> result = new HashMap<>();
        for (Map.Entry<K, Supplier<Object>> e : serializer.entrySet()) {
            result.put(e.getKey(), e.getValue().get());
        }
        return result;
    }
    public Object deserialize(Map<K, Object> objectMap) {
        Object[] objects = new Object[deserializer.size()];
        int i = 0;
        for (Function<Map<K, Object>, Object> function : deserializer) {
            objects[i] = function.apply(objectMap);
            i++;
        }
        return instantiator.invoke(objects);
    }

    public static class SerializerEntry<K, I> implements Map.Entry<K, Supplier<Object>>{
        MapperBuilder<K, I> builder;
        K key;
        Supplier<Object> value;
        public SerializerEntry(K key, MapperBuilder<K, I> builder) {
            this.key = key;
            this.builder = builder;
        }
        public MapperBuilder<K, I> getter(Supplier<Object> getter) {
            value = getter;
            MapperBuilder<K, I> temp = builder;
            builder = null;
            temp.serializers.entrySet().add(this);
            return temp;
        }

        @Override
        public K getKey() {
            return key;
        }

        @Override
        public Supplier<Object> getValue() {
            return value;
        }

        @Override
        public Supplier<Object> setValue(Supplier<Object> value) {
            Supplier<Object> old = this.value;
            this.value = value;
            return old;
        }
    }

    public static class MapperBuilder<K, I> {
        private final List<Function<Map<K, Object>, Object>> deserializers;
        private final Map<K, Supplier<Object>> serializers;
        private CtorAny<I> instantiator;

        public MapperBuilder() {
            this.deserializers = new ArrayList<>();
            this.serializers = new HashMap<>();
        }


        public SerializerEntry<K, I> field(K key) {
            deserializers.add(m -> m.get(key));
            return new SerializerEntry<>(key, this);
        }

        public MapperBuilder<K, I> apply(CtorAny<I> ctor) {
            this.instantiator = ctor;
            return this;
        }

        public XMapper<K, I> build() {
            return new XMapper<>(deserializers, serializers, instantiator);
        }
    }
}
