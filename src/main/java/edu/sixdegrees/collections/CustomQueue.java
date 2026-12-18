package edu.sixdegrees.collections;

/** Array-backed circular FIFO queue for BFS; java.util.Queue implementations are prohibited by the assignment.
 * @param <E> element type stored in the queue
 * Responsible: Tuna. */
public final class CustomQueue<E> implements Frontier<E> {
    /** Creates an empty queue with positive capacity.
 * @param capacity starting storage capacity.
 * Responsible: Tuna. */
    public CustomQueue(int capacity){throw new UnsupportedOperationException("TODO: implement circular queue");}
    /** {@inheritDoc}
 * Responsible: Tuna. */ public void add(E value){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Tuna. */ public E remove(){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Tuna. */ public boolean isEmpty(){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Tuna. */ public int size(){throw new UnsupportedOperationException("TODO");}
}
