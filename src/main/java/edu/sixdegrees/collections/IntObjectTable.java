package edu.sixdegrees.collections;

public interface IntObjectTable<V> {

    V put(int key, V value);

    V get(int key);

    boolean containsKey(int key);

    V remove(int key);

    int size();
}
