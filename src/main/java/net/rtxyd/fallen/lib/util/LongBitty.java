package net.rtxyd.fallen.lib.util;

import java.util.Iterator;
import java.util.function.LongConsumer;

public record LongBitty(long value) implements IBitty<LongBitty, LongBitty.LongBittyBuilder> {

    public static final LongBitty EMPTY = new LongBitty(0L);
    public static final LongBitty FULL = new LongBitty(Long.MAX_VALUE);

    public static LongBitty of(int a, int b) {
        return new LongBitty(((long) a << 32) | (b & 0xFFFFFFFFL));
    }

    public static LongBitty of(long value) {
        return new LongBitty(value);
    }

    public boolean matches(LongBitty other) {
        return value == other.value;
    }

    public boolean contains(LongBitty other) {
        return (value & other.value) == other.value;
    }

    public boolean isEmpty() {
        return value == 0L;
    }

    @Override
    public int bitCount() {
        return Long.bitCount(value);
    }

    public LongBitty intersection(LongBitty other) {
        return new LongBitty(value & other.value);
    }

    public LongBitty difference(LongBitty other) {
        return new LongBitty(value & ~other.value);
    }

    public LongBitty union(LongBitty other) {
        return new LongBitty(value | other.value);
    }

    public int high() {
        return (int) (value >>> 32);
    }

    public int low() {
        return (int) value;
    }

    /**
     * Creates a mutable copy.
     */
    public LongBittyBuilder toBuilder() {
        return new LongBittyBuilder(value);
    }

    public LongBittyIterator iterator() {
        return new LongBittyIterator(value);
    }

    public void forEachBit(LongConsumer consumer) {
        long remaining = value;

        while (remaining != 0L) {
            long bit = Long.lowestOneBit(remaining);
            remaining &= ~bit;

            consumer.accept(bit);
        }
    }

    public static class LongBittyIterator implements Iterator<LongBitty> {
        private long remaining;

        private LongBittyIterator(long value) {
            this.remaining = value;
        }

        /**
         * Returns the next single-bit bitty.
         * Returns null when iteration is complete.
         */
        public LongBitty next() {
            if (remaining == 0L) {
                return null;
            }

            long bit = Long.lowestOneBit(remaining);
            remaining &= ~bit;

            return new LongBitty(bit);
        }

        public boolean hasNext() {
            return remaining != 0L;
        }

        public long remaining() {
            return remaining;
        }
    }

    public static class LongBittyBuilder implements IBittyBuilder<LongBitty, LongBittyBuilder> {
        private long value;

        public LongBittyBuilder() {
            this(0L);
        }

        public LongBittyBuilder(long value) {
            this.value = value;
        }

        public LongBittyBuilder(LongBitty bitty) {
            this(bitty.value());
        }

        public LongBittyBuilder apply(LongBitty bitty) {
            value |= bitty.value();
            return this;
        }

        public LongBittyBuilder remove(LongBitty bitty) {
            value &= ~bitty.value();
            return this;
        }

        public LongBittyBuilder clear() {
            value = 0L;
            return this;
        }

        public boolean contains(LongBitty bitty) {
            return (value & bitty.value()) == bitty.value();
        }

        public boolean isEmpty() {
            return value == 0L;
        }

        public long getValue() {
            return value;
        }

        public LongBitty build() {
            return new LongBitty(value);
        }
    }

}
