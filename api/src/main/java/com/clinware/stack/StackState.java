package com.clinware.stack;

/**
 * Snapshot of the stack returned by most endpoints. See README for the JSON contract.
 * Values are strings so that 64-bit integers survive JavaScript clients exactly.
 */
public class StackState {
    public String[] items;
    public int size;
    public String top;
    public String min;

    /** Caller must hold the stack's lock so the snapshot is consistent. */
    public static StackState of(MinStack stack) {
        long[] values = stack.toArray();
        String[] items = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            items[i] = Long.toString(values[i]);
        }
        StackState s = new StackState();
        s.items = items;
        s.size = values.length;
        s.top = stack.isEmpty() ? null : Long.toString(stack.peek());
        s.min = stack.isEmpty() ? null : Long.toString(stack.min());
        return s;
    }
}
