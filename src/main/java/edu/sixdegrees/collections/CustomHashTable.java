package edu.sixdegrees.collections;

public final class CustomHashTable<V> implements IntObjectTable<V> {
    private Node<V>[] buckets;
    private int size = 0;

    private static class Node<V>{
        int key;
        V value;
        Node<V> next;

        public Node(int key, V value, Node<V> next){
            this.key = key;
            this.value = value;
            this.next = next;
        }
    
    }
    public CustomHashTable(int capacity) {
        if (capacity <= 0){
            throw new IllegalArgumentException();
        }
        buckets = (Node<V>[]) new Node[capacity];
        
    }

    private int hashIndex(int key){
        int index = key % buckets.length;

        if (index < 0) {
            index += buckets.length;
        }
        return index;
    }
    
    public V put(int key, V value) {
        if (value == null) {
            throw new IllegalArgumentException();
        }

        Node<V> temp = buckets[hashIndex(key)];
        while (temp != null && temp.key != key) {
            temp = temp.next;
        }

        if (temp != null) {
            V oldValue = temp.value;
            temp.value = value;
            return oldValue;
        }

        buckets[index] = new Node<>(key, value, buckets[index]);
        size++;

        return null;
    }

    public V get(int key) {
        Node<V> temp = buckets[hashIndex(key)];
        while (temp != null && temp.key != key){
            temp = temp.next;
        }

        if (temp != null) { return temp.value; }
        return null;
    }

    public boolean containsKey(int key) {
        
    }

    public V remove(int key) {
        throw new UnsupportedOperationException("TODO");
    }

    public int size() {
        throw new UnsupportedOperationException("TODO");
    }
}
