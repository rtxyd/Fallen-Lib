package net.rtxyd.fallen.lib.util;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * A fixed-capacity slot array with periodically stable indexes, FIFO eviction and slot reuse.
 *
 * <p>At most time, the elements have stable indexes, you can keep it, but it is
 * not guaranteed these indexes are permanent, since evicting exists. An extra context
 * for retrieving the elements is recommended.
 *
 * <p>On evicting adding, you can check if the indexed element is the evicted one by
 * {@code getLastEvictedIndex()} or check with {@code isLastEvicted(int index)}
 *
 * <p>This class is not thread-safe. Concurrent access must be synchronized
 * externally.
 *
 * @param <T> the element type
 */
public class EvictingSlotArray<T> implements Iterable<T>{

    public static final int NONE = -1;

    private Object[] elements;
    private int[] prev;
    private int[] next;

    // FIFO linked list head and tail
    private int first = NONE;
    private int last = NONE;

    // Stack of empty slot indexes
    private int[] emptySlots;
    private int emptySize;

    private int size;
    private int modCount;

    // Index evicted by the last add operation
    private int lastEvicted = NONE;

    public EvictingSlotArray(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity");
        }

        elements = new Object[capacity];
        prev = new int[capacity];
        next = new int[capacity];
        emptySlots = new int[capacity];

        Arrays.fill(prev, NONE);
        Arrays.fill(next, NONE);

        // Initialize in reverse order so the first allocated index is 0
        for (int i = 0; i < capacity; i++) {
            emptySlots[i] = capacity - 1 - i;
        }

        emptySize = capacity;
    }

    /**
     * Adds an element.
     * Uses an empty slot first. When full, evicts the oldest element.
     *
     * <p></>The previous eviction marker is updated on every successful call.
     * It is cleared when no eviction occurs.
     *
     * @return the index where the element is stored
     */
    public int add(T element) {
        return add(element, null);
    }

    /**
     * Adds an element and invokes the callback when an element is evicted.
     * The callback is invoked before the old element is replaced.
     *
     * @param element the element to add
     * @param onEvicted the callback invoked with the evicted element
     * @return the index where the element is stored
     */
    @SuppressWarnings("unchecked")
    public int add(T element, Consumer<? super T> onEvicted) {
        if (element == null) {
            throw new NullPointerException("Element cannot be null");
        }

        int index;
        T evicted = null;

        if (emptySize > 0) {
            index = emptySlots[emptySize - 1];
        } else {
            if (first == NONE) {
                throw new IllegalStateException("Capacity is zero");
            }

            index = first;
            evicted = (T) elements[index];

            if (onEvicted != null) {
                int expectedModCount = modCount;
                onEvicted.accept(evicted);

                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
            }
        }

        if (evicted == null) {
            index = pollEmpty();
            size++;
        } else {
            unlink(index);
        }

        elements[index] = element;
        linkLast(index);

        lastEvicted = evicted == null ? NONE : index;
        modCount++;

        return index;
    }

    /**
     * Removes the element at the specified index.
     */
    public void remove(int index) {
        checkIndex(index);

        if (elements[index] == null) {
            return;
        }

        unlink(index);

        elements[index] = null;
        prev[index] = NONE;
        next[index] = NONE;

        offerEmpty(index);
        size--;
        modCount++;
    }

    /**
     * Gets the element at the specified index.
     */
    @SuppressWarnings("unchecked")
    public T get(int index) {
        checkIndex(index);
        return (T) elements[index];
    }

    /**
     * Checks whether the specified slot is empty.
     */
    public boolean isEmpty(int index) {
        checkIndex(index);
        return elements[index] == null;
    }

    /**
     * Expands the capacity without changing existing element indexes.
     */
    public void expand(int newCapacity) {
        int oldCapacity = elements.length;

        if (newCapacity <= oldCapacity) {
            return;
        }

        elements = Arrays.copyOf(elements, newCapacity);
        prev = Arrays.copyOf(prev, newCapacity);
        next = Arrays.copyOf(next, newCapacity);
        emptySlots = Arrays.copyOf(emptySlots, newCapacity);

        Arrays.fill(prev, oldCapacity, newCapacity, NONE);
        Arrays.fill(next, oldCapacity, newCapacity, NONE);

        // Add new indexes to the empty slot stack
        for (int i = newCapacity - 1; i >= oldCapacity; i--) {
            offerEmpty(i);
        }
        modCount++;
    }

    /**
     * Maintain the element node with array
     * For example:
     * {@literal
     * elements = [A, B, C, null]
     * FIFO linked list node：
     * first              last
     *   ↓                  ↓
     *   A  ⇄  B  ⇄  C
     * Add D:
     * first                     last
     *   ↓                         ↓
     *   A  ⇄  B  ⇄  C  ⇄  D
     * }
     * @param index the element index
     */
    private void linkLast(int index) {
        prev[index] = last;
        next[index] = NONE;

        if (last == NONE) {
            first = index;
        } else {
            next[last] = index;
        }

        last = index;
    }

    /**
     * Removes an element node from the linked list.
     *
     * @param index the element index
     */
    private void unlink(int index) {
        int p = prev[index];
        int n = next[index];

        if (p == NONE) {
            first = n;
        } else {
            next[p] = n;
        }

        if (n == NONE) {
            last = p;
        } else {
            prev[n] = p;
        }

        prev[index] = NONE;
        next[index] = NONE;
    }

    /**
     * Retrieves an empty slot index from the stack.
     *
     * @return an empty slot index
     */
    private int pollEmpty() {
        return emptySlots[--emptySize];
    }

    /**
     * Pushes an empty slot index onto the stack.
     *
     * @param index the empty slot index
     */
    private void offerEmpty(int index) {
        emptySlots[emptySize++] = index;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= elements.length) {
            throw new IndexOutOfBoundsException(index);
        }
    }

    /**
     * @return how many non-null elements
     */
    public int size() {
        return size;
    }

    /**
     *
     * @return current capacity which means full elements containing null
     */
    public int capacity() {
        return elements.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == elements.length;
    }

    public int getFirstIndex() {
        return first;
    }

    /**
     *
     * @param index the element index you want to query
     * @return the previous non-null index
     */
    public int getPreviousIndex(int index) {
        checkIndex(index);
        return prev[index];
    }

    /**
     *
     * @param index the element index you want to query
     * @return the next non-null index
     */
    public int getNextIndex(int index) {
        checkIndex(index);
        return next[index];
    }

    /**
     *
     * @return the last non-null index
     */
    public int getLastIndex() {
        return last;
    }

    /**
     *
     * @return evicted index by last adding
     */
    public int getLastEvictedIndex() {
        return lastEvicted;
    }

    /**
     * check if the giving index equals to last evicted
     * @param index the giving index
     * @return if it's the last evicted index
     */
    public boolean isLastEvicted(int index) {
        return index == lastEvicted;
    }

    /**
     * @param action the action you want to do, return true to continue, false for break
     */
    public void forEach(Predicate<? super T> action) {
        for (int i = first; i != NONE; ) {
            int next = this.next[i];

            if (!action.test(get(i))) {
                break;
            }

            i = next;
        }
    }

    @Override
    public @NotNull Iterator<T> iterator() {
        return new Iterator<>() {
            private int nextIndex = first;
            private int lastReturned = NONE;
            private int expectedModCount = modCount;

            private void checkModCount() {
                if (modCount != expectedModCount) {
                    throw new ConcurrentModificationException();
                }
            }

            @Override
            public boolean hasNext() {
                return nextIndex != NONE;
            }

            @Override
            public T next() {
                checkModCount();

                if (nextIndex == NONE) {
                    throw new NoSuchElementException();
                }

                lastReturned = nextIndex;
                nextIndex = next[lastReturned];

                return get(lastReturned);
            }

            @Override
            public void remove() {
                checkModCount();

                if (lastReturned == NONE) {
                    throw new IllegalStateException();
                }

                EvictingSlotArray.this.remove(lastReturned);

                expectedModCount = modCount;
                lastReturned = NONE;
            }
        };
    }
}