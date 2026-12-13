package net.rtxyd.fallen.lib.util.call;

@FunctionalInterface
public interface PredicatorAny {
    boolean test(Object... args);
}