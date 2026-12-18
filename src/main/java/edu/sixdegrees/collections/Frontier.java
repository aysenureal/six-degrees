package edu.sixdegrees.collections;

/** Minimal search-frontier contract shared by FIFO and LIFO implementations.
 * @param <E> element type stored in the frontier
 * Responsible: Tuna. */
public interface Frontier<E> {
    /** Adds one non-null element.
 * @param value element to add.
 * Responsible: Tuna. */
    void add(E value);
    /** Removes the next element according to the implementation policy.
 * @return next element.
 * @throws java.util.NoSuchElementException when empty.
 * Responsible: Tuna. */
    E remove();
    /** Tests whether no elements remain.
 * @return true when empty.
 * Responsible: Tuna. */
    boolean isEmpty();
    /** Returns the element count.
 * @return current count.
 * Responsible: Tuna. */
    int size();
}
