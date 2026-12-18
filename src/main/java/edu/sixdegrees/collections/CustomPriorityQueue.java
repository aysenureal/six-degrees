package edu.sixdegrees.collections;

import java.util.Comparator;

/** Binary min-heap priority queue required for ranked output; do not substitute java.util.PriorityQueue.
 * @param <E> element type ordered by the supplied comparator
 * Responsible: Fatıma. */
public final class CustomPriorityQueue<E> {
    /** Creates an empty heap.
 * @param comparator defines the smallest element.
 * @throws IllegalArgumentException for null comparator.
 * Responsible: Fatıma. */ public CustomPriorityQueue(Comparator<? super E> comparator){throw new UnsupportedOperationException("TODO: implement binary min-heap");}
    /** Inserts an item and restores heap order.
 * @param value non-null item.
 * Responsible: Fatıma. */ public void add(E value){throw new UnsupportedOperationException("TODO");}
    /** Removes the least item.
 * @return least item.
 * @throws java.util.NoSuchElementException when empty.
 * Responsible: Fatıma. */ public E remove(){throw new UnsupportedOperationException("TODO");}
    /** Checks whether the heap has no elements without changing it.
 * @return true when no items remain; this does not modify the heap.
 * Responsible: Fatıma. */ public boolean isEmpty(){throw new UnsupportedOperationException("TODO");}
    /** Reports the current number of stored elements.
 * @return number of items currently stored in the heap.
 * Responsible: Fatıma. */ public int size(){throw new UnsupportedOperationException("TODO");}
}
