package edu.sixdegrees.collections;

import java.util.Comparator;
import java.util.NoSuchElementException;

public final class CustomPriorityQueue<E> {
    private static final int DEFAULT_CAPACITY = 16;

    private final Comparator<? super E> comparator;
    private Object[] heap;
    private int size;


    public CustomPriorityQueue(Comparator<? super E> comparator) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator shouldn't be NULL");
        }
        this.comparator = comparator;
        this.heap = new Object[DEFAULT_CAPACITY];
    }


    public void add(E value) {
        if (value == null) {
            throw new IllegalArgumentException("Value shouldn't be NULL");
        }
        if (size == heap.length) {
            grow();
        }
        heap[size] = value;
        siftUp(size);
        size++;
    }


    @SuppressWarnings("unchecked")
    public E remove() {
        if (size == 0) {
            throw new NoSuchElementException("Priority queue is EMPTY");
        }
        E min = (E) heap[0];
        size--;
        if (size > 0) {
            E last = (E) heap[size];
            heap[size] = null;
            heap[0] = last;
            siftDown(0);
        } else {
            heap[0] = null;
        }
        return min;
    }


    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    private void grow() {
        int newCapacity = heap.length * 2;
        Object[] next = new Object[newCapacity];
        System.arraycopy(heap, 0, next, 0, size);
        heap = next;
    }

    @SuppressWarnings("unchecked")
    private void siftUp(int index) {
        E target = (E) heap[index];
        while (index > 0) {
            int parent = (index - 1) >>> 1;
            E parentValue = (E) heap[parent];
            if (comparator.compare(target, parentValue) >= 0) {
                break;
            }
            heap[index] = parentValue;
            index = parent;
        }
        heap[index] = target;
    }

    @SuppressWarnings("unchecked")
    private void siftDown(int index) {
        E target = (E) heap[index];
        int half = size >>> 1;
        while (index < half) {
            int child = (index << 1) + 1;
            int right = child + 1;
            E childValue = (E) heap[child];
            if (right < size && comparator.compare((E) heap[right], childValue) < 0) {
                child = right;
                childValue = (E) heap[child];
            }
            if (comparator.compare(target, childValue) <= 0) {
                break;
            }
            heap[index] = childValue;
            index = child;
        }
        heap[index] = target;
    }
}
