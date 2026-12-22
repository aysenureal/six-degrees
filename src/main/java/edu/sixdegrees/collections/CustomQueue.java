package edu.sixdegrees.collections;

import java.util.NoSuchElementException;

public final class CustomQueue<E> implements Frontier<E> {
	
	private Object[] elements;
	private int head;
	private int tail;
	private int size;
	
	public CustomQueue(int capacity) {
		if (capacity <= 0) {
			throw new IllegalArgumentException("Capacity must be greater than 0.");
		}
		this.elements = new Object[capacity];
		this.head=0;
		this.tail=0;
		this.size=0;
	}
	
	@Override
	public void add(E value) {
		if (value == null) {
			throw new IllegalArgumentException("Value must not be null");
		}
		if (size==elements.length) {
			resize();
		}
		elements[tail] = value;
		tail = (tail+1) % elements.length;
		size++;
	}
	
	@Override
	public E remove() {
		if (size == 0) {
			throw new NoSuchElementException("Queue is empty");
		}
		E value = (E) elements[head];
		elements[head] = null;
		head = (head + 1) % elements.length;
		size--;
		return value;
	}
	
	@Override
	public boolean isEmpty() {
		return size == 0;
	}
	
	@Override
	public int size() {
		return size;
	}
	
	private void resize() {
		Object[] newElements = new Object[elements.length * 2];
		for (int i = 0; i < size; i++) {
			newElements[i] = elements[(head + i) % elements.length];
		}
		elements = newElements;
		head = 0;
		tail = size;
	}
	
}
