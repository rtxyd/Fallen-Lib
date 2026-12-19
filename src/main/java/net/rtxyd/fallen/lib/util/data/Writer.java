package net.rtxyd.fallen.lib.util.data;

@FunctionalInterface
public interface Writer<V, D> {
    D write(V value);
}
