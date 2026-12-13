package net.rtxyd.fallen.lib.util.data;

public interface IStringKeyIDataMap<T> extends IDataMap<T> {

    IDataConverter<T> converter();

    default T get(String key) {
        return get(converter().createString(key));
    }

    default void put(String key, T value) {
        put(converter().createString(key), value);
    }
}