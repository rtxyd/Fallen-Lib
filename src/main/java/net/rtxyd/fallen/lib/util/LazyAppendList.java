package net.rtxyd.fallen.lib.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

public class LazyAppendList<T> {
    private List<T> list;

    public void add(T item, int capacity) {
        if (list == null)
            list = new ArrayList<>(capacity);

        list.add(item);
    }

    public boolean isEmpty() {
        return list == null || list.isEmpty();
    }

    public List<T> get() {
        return list;
    }

    public void clear() {
        list = null;
    }

    public T[] toArray(IntFunction<T[]> generator) {
        return list == null ? null : list.toArray(generator);
    }
}