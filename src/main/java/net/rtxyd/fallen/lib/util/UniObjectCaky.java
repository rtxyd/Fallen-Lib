package net.rtxyd.fallen.lib.util;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public final class UniObjectCaky implements IObjectCaky {

    private final Map<CakyKey, ICakyEntry<?, ?>> entries = new HashMap<>();

    @SuppressWarnings({"unchecked", "Synchronization", "SynchronizationOnLocalVariableOrMethodParameter"})
    @Override
    public <S, T> T resolve(S obj, CakyKey key, CakyLoader<S, T> loader, CakyReviewer<S> reviewer) {
        ICakyEntry<S, T> entry = (ICakyEntry<S, T>) entries.get(key);
        CakyKey.Type type = key.type();
        if (entry == null) {
            synchronized (this) {
                entry = (ICakyEntry<S, T>) entries.get(key);
                if (entry == null) {
                    T value = loader.load(obj);
                    switch (type) {
                        case SINGLETON -> entry = new FinalCakyEntry<>(value, 0, loader, a -> 0);
                        case MANUAL -> entry = new ManualCakyEntry<>(value, reviewer.review(obj));
                        default -> entry = new FinalCakyEntry<>(value, reviewer.review(obj), loader, reviewer);
                    }
                    entries.put(key, entry);
                }
            }
        } else {
            int newFingerprint = entry.review(reviewer, obj);
            if (entry.getFingerprint() != newFingerprint) {
                synchronized (entry) {
                    if (entry.getFingerprint() != newFingerprint) {
                        entry.setValue(loader.load(obj));
                        entry.setFingerprint(reviewer.review(obj));
                    }
                }
            }
        }
        return entry.getValue();
    }

    static final class FinalCakyEntry<S, T> implements ICakyEntry<S, T> {
        volatile T value;
        volatile int fingerprint;
        CakyLoader<S, T> loader;
        CakyReviewer<S> reviewer;

        FinalCakyEntry(T value, int fingerprint, CakyLoader<S, T> loader, CakyReviewer<S> reviewer) {
            this.value = value;
            this.fingerprint = fingerprint;
            this.loader = loader;
            this.reviewer = reviewer;
        }

        @Override
        public @NotNull CakyKey.Type getType() {
            return CakyKey.Type.FINAL;
        }

        @Override
        public int getFingerprint() {
            return this.fingerprint;
        }

        @Override
        public void setFingerprint(int value) {
            this.fingerprint = value;
        }

        @Override
        public int review(CakyReviewer<S> reviewer, S o) {
            return this.reviewer.review(o);
        }

        @Override
        public T load(CakyLoader<S, T> loader, S o) {
            return this.loader.load(o);
        }

        @Override
        public T getValue() {
            return value;
        }

        @Override
        public void setValue(T value) {
            this.value = value;
        }
    }

    static final class ManualCakyEntry<S, T> implements ICakyEntry<S, T> {
        volatile T value;
        volatile int fingerprint;

        ManualCakyEntry(T value, int fingerprint) {
            this.value = value;
            this.fingerprint = fingerprint;
        }

        @Override
        public @NotNull CakyKey.Type getType() {
            return CakyKey.Type.MANUAL;
        }

        @Override
        public int getFingerprint() {
            return this.fingerprint;
        }

        @Override
        public void setFingerprint(int value) {
            this.fingerprint = value;
        }

        @Override
        public int review(CakyReviewer<S> reviewer, S o) {
            return reviewer.review(o);
        }

        @Override
        public T load(CakyLoader<S, T> loader, S o) {
            return loader.load(o);
        }

        @Override
        public T getValue() {
            return value;
        }

        @Override
        public void setValue(T value) {
            this.value = value;
        }
    }
}