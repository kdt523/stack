package com.clinware.stack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinStackTest {

    @Test
    void pushPopIsLastInFirstOut() {
        MinStack s = new MinStack();
        s.push(1);
        s.push(2);
        s.push(3);
        assertEquals(3, s.pop());
        assertEquals(2, s.pop());
        assertEquals(1, s.pop());
        assertTrue(s.isEmpty());
    }

    @Test
    void peekDoesNotRemove() {
        MinStack s = new MinStack();
        s.push(10);
        assertEquals(10, s.peek());
        assertEquals(1, s.size());
    }

    @Test
    void minTracksSmallestValue() {
        MinStack s = new MinStack();
        s.push(5);
        s.push(2);
        s.push(8);
        assertEquals(2, s.min());
        s.pop();
        s.pop();
        assertEquals(5, s.min());
    }

    @Test
    void duplicateMinimumSurvivesPopOfOneCopy() {
        MinStack s = new MinStack();
        s.push(3);
        s.push(1);
        s.push(1);
        s.pop();
        assertEquals(1, s.min());
        s.pop();
        assertEquals(3, s.min());
    }

    @Test
    void handlesExtreme64BitValues() {
        MinStack s = new MinStack();
        s.push(Long.MAX_VALUE);
        s.push(Long.MIN_VALUE);
        s.push(0);
        assertEquals(Long.MIN_VALUE, s.min());
        assertEquals(0, s.pop());
        assertEquals(Long.MIN_VALUE, s.pop());
        assertEquals(Long.MAX_VALUE, s.min());
        assertEquals(Long.MAX_VALUE, s.peek());
    }

    @Test
    void growsBeyondInitialCapacity() {
        MinStack s = new MinStack();
        int n = 10_000;
        for (int i = n; i > 0; i--) {
            s.push(i);
        }
        assertEquals(n, s.size());
        assertEquals(1, s.min());
        long[] items = s.toArray();
        assertEquals(n, items.length);
        assertEquals(n, items[0]);
        assertEquals(1, items[n - 1]);
        for (int i = 1; i <= n; i++) {
            assertEquals(i, s.pop());
        }
        assertTrue(s.isEmpty());
    }

    @Test
    void toArrayIsBottomFirstCopy() {
        MinStack s = new MinStack();
        s.push(5);
        s.push(2);
        s.push(8);
        long[] items = s.toArray();
        assertArrayEquals(new long[] {5, 2, 8}, items);
        items[0] = 99;
        assertEquals(5, s.toArray()[0]);
    }

    @Test
    void emptyStackOperationsThrow() {
        MinStack s = new MinStack();
        assertEquals(0, s.size());
        assertEquals(0, s.toArray().length);
        assertThrows(IllegalStateException.class, s::pop);
        assertThrows(IllegalStateException.class, s::peek);
        assertThrows(IllegalStateException.class, s::min);
    }
}
