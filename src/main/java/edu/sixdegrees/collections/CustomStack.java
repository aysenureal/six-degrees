package edu.sixdegrees.collections;

import java.util.NoSuchElementException;

public final class CustomStack<E> implements Frontier<E> {
	
	private Object[] elements;
	private int size;
	
	public CustomStack(int capacity) {
		if (capacity <= 0) {
			throw new IllegalArgumentException("Capacity must be greater than 0.");
		}
		this.elements = new Object[capacity];
		this.size = 0;
	}

	@Override
	public void add(E value) {
		if ( value == null) {
			throw new IllegalArgumentException("Value must not be null");
		}
		
		if (size == elements.length) {
			resize();
		}
		elements[size] = value;
		size++;
	}
	
	@Override
	public E remove() {
		if (size == 0) {
			throw new NoSuchElementException("Stack is empty");
		}
		size--;
		E value = (E) elements[size];
		elements[size] = null;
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
			newElements[i] = elements[i];
		}
		
		elements = newElements;
	}

}
