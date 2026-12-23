package edu.sixdegrees.collections;

import java.util.AbstractList;
import java.util.Collection;

//  Our own resizable array, we use it instead of java.util.ArrayList
//  It extends AbstractList so it can be used wherever the project expects a List
public final class CustomArrayList<E> extends AbstractList<E> {
    private Object[] elements; //  Stores the elements
    private int size; //  How many elements there are

    public CustomArrayList() {
        elements = new Object[10];
        size = 0;
    }

    //  Creates a list with the same elements, O(n), n = number of elements
    public CustomArrayList(Collection<? extends E> other) {
        elements = new Object[Math.max(10, other.size())];
        size = 0;
        for (E element : other) {
            add(element);
        }
    }

    //  Adds an element to the end, O(1) on average, O(n) if resize is needed
    @Override
    public boolean add(E element) {
        if (size == elements.length) {
            resize();
        }
        elements[size] = element;
        size++;
        return true;
    }

    //  Gets the element at the position, O(1)
    @SuppressWarnings("unchecked")
    @Override
    public E get(int index) {
        checkIndex(index);
        return (E) elements[index];
    }

    //  Replaces the element at the position and returns the old one, O(1)
    @Override
    public E set(int index, E element) {
        E old = get(index);
        elements[index] = element;
        return old;
    }

    //  Removes all elements, O(1)
    @Override
    public void clear() {
        elements = new Object[10];
        size = 0;
    }

    @Override
    public int size() {
        return size;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", size: " + size);
        }
    }

    //  Creates an array with double the size and copies the elements, O(n)
    private void resize() {
        Object[] bigger = new Object[elements.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = elements[i];
        }
        elements = bigger;
    }
}
