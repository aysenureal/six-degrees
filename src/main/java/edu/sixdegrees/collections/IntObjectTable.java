package edu.sixdegrees.collections;

/** Custom integer-key table contract required for actor, movie, and index lookups; do not replace with HashMap.
 * @param <V> non-null value type associated with integer keys
 * Responsible: Ayşenur. */
public interface IntObjectTable<V> {
    /** Stores or replaces a value.
 * @param key integer key;
 * @param value non-null value.
 * @return previous value or null when absent.
 * @throws IllegalArgumentException for a null value.
 * Responsible: Ayşenur. */
    V put(int key, V value);
    /** Finds a value.
 * @param key key to find.
 * @return stored value or null when absent.
 * Responsible: Ayşenur. */
    V get(int key);
    /** Checks membership independently of stored values.
 * @param key key to test.
 * @return true when present.
 * Responsible: Ayşenur. */
    boolean containsKey(int key);
    /** Removes an entry.
 * @param key key to remove.
 * @return removed value or null when absent.
 * Responsible: Ayşenur. */
    V remove(int key);
    /** Reports entry count.
 * @return number of stored mappings.
 * Responsible: Ayşenur. */
    int size();
}
