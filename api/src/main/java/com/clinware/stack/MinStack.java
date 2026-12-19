package com.clinware.stack;

/**
 * A stack of signed 64-bit integers that can also report its minimum.
 *
 * Storage is two parallel plain arrays: {@code values[i]} is the i-th value
 * (0 = bottom) and {@code mins[i]} is the minimum of {@code values[0..i]}.
 * The minimum of the whole stack is therefore always {@code mins[size - 1]},
 * which makes min() O(1) and pop() restore the previous minimum for free.
 * Both arrays double when full, so push is amortised O(1).
 *
 * Not thread-safe on its own; callers that share an instance must synchronise.
 */
public class MinStack {

    private static final int INITIAL_CAPACITY = 16;
    /** Largest array size the JVM reliably allows. */
    private static final int MAX_CAPACITY = Integer.MAX_VALUE - 8;

    private long[] values = new long[INITIAL_CAPACITY];
    private long[] mins = new long[INITIAL_CAPACITY];
    private int size;

    /** Pushes a value onto the top of the stack. */
    public void push(long value) {
        if (size == values.length) {
            grow();
        }
        mins[size] = size == 0 ? value : Math.min(value, mins[size - 1]);
        values[size] = value;
        size++;
    }

    /** Removes and returns the top value. */
    public long pop() {
        requireNotEmpty();
        size--;
        return values[size];
    }

    /** Returns the top value without removing it. */
    public long peek() {
        requireNotEmpty();
        return values[size - 1];
    }

    /** Returns the smallest value currently in the stack. Must be O(1). */
    public long min() {
        requireNotEmpty();
        return mins[size - 1];
    }

    /** Number of values in the stack. */
    public int size() {
        return size;
    }

    /** True when the stack holds no values. */
    public boolean isEmpty() {
        return size == 0;
    }

    /** Copy of the values, index 0 = bottom, last index = top. O(n) is fine here. */
    public long[] toArray() {
        long[] copy = new long[size];
        System.arraycopy(values, 0, copy, 0, size);
        return copy;
    }

    private void requireNotEmpty() {
        if (size == 0) {
            throw new IllegalStateException("stack is empty");
        }
    }

    private void grow() {
        if (values.length >= MAX_CAPACITY) {
            throw new IllegalStateException("stack is full");
        }
        int newCapacity = (int) Math.min((long) values.length * 2, MAX_CAPACITY);
        long[] newValues = new long[newCapacity];
        long[] newMins = new long[newCapacity];
        System.arraycopy(values, 0, newValues, 0, size);
        System.arraycopy(mins, 0, newMins, 0, size);
        values = newValues;
        mins = newMins;
    }
}
