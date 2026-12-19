package net.rtxyd.fallen.lib.util.call;

import java.util.HashMap;
import java.util.Map;

public abstract class TunnelCallbackBox<T> {

    private final ThreadLocal<Map<T, PredicatorAny>> storage = ThreadLocal.withInitial(HashMap::new);

    private Map<T, PredicatorAny> getBox() {
        return storage.get();
    }

    public PredicatorAny submit(T key, PredicatorAny value) {
        return getBox().put(key, value);
    }

    public PredicatorAny get(T key) {
        return getBox().get(key);
    }

    public PredicatorAny take(T key) {
        return getBox().remove(key);
    }

    public void clear() {
        getBox().clear();
    }

    public void executeAll(Object... args) {
        try {
            storage.get().entrySet().removeIf(e -> e.getValue().test(args));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
