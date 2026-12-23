package edu.sixdegrees.collections;

public final class CustomHashTable<V> implements IntObjectTable<V> {

    private Node<V>[] buckets;
    private int size = 0;

    private static class Node<V> {
        int key;
        V value;
        Node<V> next;

        public Node(int key, V value, Node<V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    public CustomHashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException();
        }

        buckets = (Node<V>[]) new Node[capacity];
    }

    private int hashIndex(int key) {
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

        int index = hashIndex(key);
        Node<V> temp = buckets[index];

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

        double loadFactor = (double) size / buckets.length;
        if (loadFactor > 0.75) { resize(); }

        return null;
    }

    public V get(int key) {
        int index = hashIndex(key);
        Node<V> temp = buckets[index];

        while (temp != null && temp.key != key) {
            temp = temp.next;
        }

        if (temp != null) {
            return temp.value;
        }

        return null;
    }

    public boolean containsKey(int key) {
        int index = hashIndex(key);
        Node<V> temp = buckets[index];

        while (temp != null) {
            if (temp.key == key) {
                return true;
            }

            temp = temp.next;
        }

        return false;
    }

    public V remove(int key) {
        int index = hashIndex(key);
        Node<V> prev = null;
        Node<V> temp = buckets[index];

        while (temp != null && temp.key != key) {
            prev = temp;
            temp = temp.next;
        }

        if (temp == null) {
            return null;
        } else if (prev == null) {
            buckets[index] = temp.next;
        } else {
            prev.next = temp.next;
        }

        V answer = temp.value;
        size--;

        return answer;
    }

    public int size() {
        return size;
    }

    private void resize() {
        if (buckets.length > Integer.MAX_VALUE / 2) {
            throw new IllegalStateException("Hash table capacity limit reached");
        }
    
        Node<V>[] oldBuckets = buckets;
        buckets = (Node<V>[]) new Node[buckets.length * 2];
    
        for (int i = 0; i < oldBuckets.length; i++) {
            Node<V> temp = oldBuckets[i];
    
            while (temp != null) {
                int tempKey = temp.key;
                V tempValue = temp.value;
    
                int newIndex = hashIndex(tempKey);
    
                buckets[newIndex] = new Node<>(tempKey, tempValue, buckets[newIndex]);
                temp = temp.next;
            }
        }
    }
}
