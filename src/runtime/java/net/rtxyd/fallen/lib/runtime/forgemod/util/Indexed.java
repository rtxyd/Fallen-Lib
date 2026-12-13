package net.rtxyd.fallen.lib.runtime.forgemod.util;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.function.Supplier;

public interface Indexed<T> extends Supplier<T> {
    int getId();

    T get();

    boolean isPresent();

    static <T> Indexed<T> simple(int index, T value) {return new SimpleIndexed<>(index, value);}

    public record SimpleIndexed<T>(int index, T value) implements Indexed<T>{

        @Override
        public int getId() {
            return this.index;
        }

        @Override
        public T get() {
            return this.value;
        }

        @Override
        public boolean isPresent() {
            return this.get() != null;
        }
    }
}
