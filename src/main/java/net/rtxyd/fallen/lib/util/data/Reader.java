package net.rtxyd.fallen.lib.util.data;

@FunctionalInterface
public interface Reader<D, V> {
    V read(D data);
}

