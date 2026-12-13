package net.rtxyd.fallen.lib.util;

import java.util.ArrayList;
import java.util.List;

public interface IBitty<
        T extends IBitty<T, B>,
        B extends IBitty.IBittyBuilder<T, B>> extends Iterable<T> {

    T union(T other);

    T intersection(T other);

    T difference(T other);

    boolean contains(T other);

    default List<T> split() {
        List<T> result = new ArrayList<>(bitCount());

        for (T bit : this) {
            result.add(bit);
        }

        return result;
    }

    boolean isEmpty();

    int bitCount();

    B toBuilder();

    public interface IBittyBuilder<
            T extends IBitty<T, B>,
            B extends IBittyBuilder<T, B>> {

        B apply(T other);

        B remove(T other);

        B clear();

        boolean contains(T other);

        T build();
    }
}