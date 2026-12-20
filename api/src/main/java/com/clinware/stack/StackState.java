package com.clinware.stack;

/** Snapshot of the stack returned by most endpoints. See README for the JSON contract. */
public class StackState {
    public long[] items;
    public int size;
    public Long top;
    public Long min;

    public static StackState of(MinStack stack) {
        StackState s = new StackState();
        s.items = stack.toArray();
        s.size = stack.size();
        s.top = stack.isEmpty() ? null : stack.peek();
        s.min = stack.isEmpty() ? null : stack.min();
        return s;
    }
}
