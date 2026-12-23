package edu.sixdegrees.collections;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomHashTableTest {

    @Test
    void collisionsAndResizeKeepEveryEntry() {
        CustomHashTable<String> table = new CustomHashTable<>(2);
        assertNull(table.put(1, "one"));
        assertNull(table.put(3, "three"));
        table.put(2, "two");

        assertEquals(3, table.size());
        assertEquals("one", table.get(1));
        assertEquals("three", table.get(3));
        assertEquals("two", table.get(2));
        assertTrue(table.containsKey(3));
    }

    @Test
    void updateReturnsOldValueAndRemoveUpdatesSize() {
        CustomHashTable<String> table = new CustomHashTable<>(4);
        table.put(7, "old");

        assertEquals("old", table.put(7, "new"));
        assertEquals(1, table.size());
        assertEquals("new", table.get(7));
        assertEquals("new", table.remove(7));
        assertNull(table.get(7));
        assertEquals(0, table.size());
    }

    @Test
    void supportsNegativeKeysAndRejectsNullValues() {
        CustomHashTable<String> table = new CustomHashTable<>(5);
        table.put(-11, "negative");
        assertEquals("negative", table.get(-11));
        assertThrows(IllegalArgumentException.class, () -> table.put(4, null));
    }
}
