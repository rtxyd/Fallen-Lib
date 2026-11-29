package net.rtxyd.fallen.lib.util.ins_attr;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public abstract class AFactorInsAttributeSystem<K, I, A extends AInsAttribute<I>, F> implements IInsAttributeSystem<K, I, A> {

    private final Map<K, I> instances;
    private final F factor;
    private final Map<K, A> attributes;

    public AFactorInsAttributeSystem(Map<K, I> instances, F factor) {
        this.instances = instances;
        this.factor = factor;
        this.attributes = Collections.unmodifiableMap(buildAttributes());
    }

    @Override
    public final Map<K, A> getAttributes() {
        return attributes;
    }

    public final F getFactor() {
        return factor;
    }

    private Map<K, A> buildAttributes() {
        Map<K, A> attrs = new HashMap<>(instances.size());
        for (Map.Entry<K, I> en : instances.entrySet()) {
            K k = en.getKey();
            attrs.put(k, parse(k, en.getValue()));
        }
        return attrs;
    }


    @Override
    public void addModifier(K key, InsAttributeModifier modifier) {
        if (modifier.getType() == InsAttributeModifier.Type.NONE) return;
        AInsAttribute<I> attribute = attributes.get(key);
        if (attribute != null) {
            attribute.addModifier(modifier);
        }
    }

    @Override
    public InsAttributeModifier removeModifier(K key, String name) {
        AInsAttribute<I> attribute = attributes.get(key);
        if (attribute != null) {
            return attribute.removeModifier(name);
        }
        return null;
    }

    public abstract A parse(K k, I v);

    public abstract I createInsWith(I old, float value);

    @Override
    public final Map<K, I> getInput() {
        return instances;
    }

    @Override
    public final Map<K, I> output() {
        Map<K, I> result = new HashMap<>();
        for (Map.Entry<K, A> entry : attributes.entrySet()) {
            result.put(entry.getKey(), entry.getValue().output(this::createInsWith));
        }
        return result;
    }
}
