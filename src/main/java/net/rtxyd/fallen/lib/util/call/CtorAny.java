package net.rtxyd.fallen.lib.util.call;

@FunctionalInterface
public interface CtorAny<T> {
    T invoke(Object... args);
}
