package net.rtxyd.fallen.lib.util.data;

import java.util.Map;

public interface IDataMap<T> {

    T get(T key);

    void put(T key, T value);

    Iterable<Map.Entry<T, T>> entries();
}