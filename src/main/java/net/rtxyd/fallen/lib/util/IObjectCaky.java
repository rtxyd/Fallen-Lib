package net.rtxyd.fallen.lib.util;

import org.jetbrains.annotations.NotNull;

public interface IObjectCaky {

    @SuppressWarnings({"unchecked", "Synchronization", "SynchronizationOnLocalVariableOrMethodParameter"})
    <S, T> T resolve(S obj, CakyKey key, UniObjectCaky.CakyLoader<S, T> loader, UniObjectCaky.CakyReviewer<S> reviewer);

    static interface ICakyEntry<S, T> {
        @NotNull CakyKey.Type getType();
        int getFingerprint();
        void setFingerprint(int value);
        int review(CakyReviewer<S> reviewer, S o);
        T load(CakyLoader<S, T> loader, S o);
        T getValue();
        void setValue(T value);
    }

    @FunctionalInterface
    public static interface CakyLoader<S, T> {
        T load(S obj);
    }

    @FunctionalInterface
    public static interface CakyReviewer<S> {
        int review(S obj);
    }

}
