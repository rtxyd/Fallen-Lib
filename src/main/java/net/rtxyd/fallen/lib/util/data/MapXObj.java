package net.rtxyd.fallen.lib.util.data;

import net.rtxyd.fallen.lib.util.call.CtorAny;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapXObj<S, I> implements XMapper<Map<S, Object>, I>{
    private final List<Deserializer<S>> deserializer;
    private final List<Serializer<I, S>> serializer;
    private final CtorAny<I> instantiator;

    public MapXObj(List<Deserializer<S>> deserializer, List<Serializer<I, S>> serializer, CtorAny<I> instantiator) {
        this.deserializer = deserializer;
        this.serializer = serializer;
        this.instantiator = instantiator;
    }

    private Map<S, Object> serialize(I instance) {
        Map<S, Object> result = new HashMap<>();
        for (Serializer<I, S> e : serializer) {
            result.put(e.key(), e.write(instance));
        }
        return result;
    }

    private I deserialize(Map<S, Object> data) {
        Object[] objects = new Object[deserializer.size()];
        int i = 0;
        for (Deserializer<S> function : deserializer) {
            objects[i++] = function.read(data);
        }
        try {
            return instantiator.invoke(objects);
        } catch (ClassCastException | NullPointerException | IllegalArgumentException e) {
            throw new IllegalArgumentException("Failed to instantiate object: invalid constructor arguments!", e);
        }
    }

    @Override
    public I read(Map<S, Object> data) {
        return deserialize(data);
    }

    @Override
    public Map<S, Object> write(I value) {
        return serialize(value);
    }
}