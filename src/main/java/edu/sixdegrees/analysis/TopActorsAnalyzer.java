package edu.sixdegrees.analysis;

import edu.sixdegrees.collections.CustomPriorityQueue;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.Actor;
import edu.sixdegrees.model.ActorPair;
import java.util.AbstractList;
import java.util.Comparator;
import java.util.List;
import java.util.RandomAccess;

public final class TopActorsAnalyzer {
    private static final int TOP_LIMIT = 10;

    private static final Comparator<ActorDistance> RANK_ORDER = (a, b) -> {
        int cmp = Integer.compare(a.distance(), b.distance());
        if (cmp != 0) {
            return cmp;
        }
        String nameA = a.actor().name();
        String nameB = b.actor().name();
        if (nameA == null && nameB != null) {
            return 1;
        }
        if (nameA != null && nameB == null) {
            return -1;
        }
        if (nameA != null && nameB != null) {
            cmp = nameA.compareToIgnoreCase(nameB);
            if (cmp != 0) {
                return cmp;
            }
        }
        return Integer.compare(a.actor().id(), b.actor().id());
    };

    public TopActorsAnalyzer() {}

    public List<ActorDistance> topTen(ActorGraph graph, int centerActorId) {
        IntIntMap distances = computeBfsDistances(graph, centerActorId);

        MinHeap pq = new MinHeap(RANK_ORDER);
        distances.forEach((actorId, dist) -> {
            if (actorId == centerActorId) {
                return;
            }
            Actor actor = graph.actor(actorId);
            if (actor != null) {
                pq.offer(new ActorDistance(actor, dist));
            }
        });

        int limit = Math.min(TOP_LIMIT, pq.size());
        ActorDistance[] top = new ActorDistance[limit];
        for (int i = 0; i < limit; i++) {
            top[i] = pq.poll();
        }
        return new FixedArrayList<>(top);
    }

    public AverageDistance averageDistance(ActorGraph graph, int centerActorId) {
        IntIntMap distances = computeBfsDistances(graph, centerActorId);

        int[] reachableCount = new int[1];
        long[] distanceSum = new long[1];
        distances.forEach((actorId, dist) -> {
            if (actorId != centerActorId) {
                reachableCount[0]++;
                distanceSum[0] += dist;
            }
        });

        int reachableNonCenter = reachableCount[0];
        int unreachableNonCenter = Math.max(0, (graph.actorCount() - 1) - reachableNonCenter);
        double mean = reachableNonCenter == 0 ? 0.0 : (double) distanceSum[0] / reachableNonCenter;
        return new AverageDistance(mean, reachableNonCenter, unreachableNonCenter);
    }
       
    public int[] distanceCounts(ActorGraph graph, int centerActorId) {
        IntIntMap distances = computeBfsDistances(graph, centerActorId);
        int[] max = new int[1];
        distances.forEach((actorId, dist) -> max[0] = Math.max(max[0], dist));

        int[] counts = new int[max[0] + 1];
        distances.forEach((actorId, dist) -> counts[dist]++);
        return counts;
    }

    
    public List<CentralActor> mostCentral(ActorGraph graph, int sampleSize) {
        CustomPriorityQueue<Actor> mostCoStars = new CustomPriorityQueue<>((a, b) ->
                Integer.compare(graph.neighbors(b.id()).size(), graph.neighbors(a.id()).size()));
        for (Actor actor : graph.actors()) {
            mostCoStars.add(actor);
        }

        CustomPriorityQueue<CentralActor> ranking = new CustomPriorityQueue<>((a, b) ->
                Double.compare(a.averageDistance(), b.averageDistance()));
        for (int i = 0; i < sampleSize && !mostCoStars.isEmpty(); i++) {
            Actor actor = mostCoStars.remove();
            ranking.add(new CentralActor(actor, averageDistance(graph, actor.id()).meanDistance()));
        }

        CentralActor[] top = new CentralActor[Math.min(TOP_LIMIT, ranking.size())];
        for (int i = 0; i < top.length; i++) {
            top[i] = ranking.remove();
        }
        return new FixedArrayList<>(top);
    }
    private IntIntMap computeBfsDistances(ActorGraph graph, int centerActorId) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph shouldn't be NULL");
        }
        if (!graph.containsActor(centerActorId)) {
            throw new IllegalArgumentException("Unknown center actor ID: " + centerActorId);
        }

        int initialCap = Math.max(16, graph.actorCount());
        IntIntMap dist = new IntIntMap(initialCap);
        IntQueue queue = new IntQueue(initialCap);

        dist.put(centerActorId, 0);
        queue.enqueue(centerActorId);

        while (!queue.isEmpty()) {
            int current = queue.dequeue();
            int nextDist = dist.getOrDefault(current, 0) + 1;
            for (ActorPair edge : graph.neighbors(current)) {
                int neighborId = edge.otherActorId(current);
                if (!dist.containsKey(neighborId)) {
                    dist.put(neighborId, nextDist);
                    queue.enqueue(neighborId);
                }
            }
        }
        return dist;
    }

    private static final class IntQueue {
        private int[] data;
        private int head;
        private int tail;
        private int size;

        IntQueue(int initialCapacity) {
            this.data = new int[Math.max(4, initialCapacity)];
        }

        boolean isEmpty() {
            return size == 0;
        }

        void enqueue(int value) {
            if (size == data.length) {
                grow();
            }
            data[tail] = value;
            tail = (tail + 1) % data.length;
            size++;
        }

        int dequeue() {
            if (size == 0) {
                throw new IllegalStateException("Queue is empty");
            }
            int value = data[head];
            head = (head + 1) % data.length;
            size--;
            return value;
        }

        private void grow() {
            int[] next = new int[data.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = data[(head + i) % data.length];
            }
            data = next;
            head = 0;
            tail = size;
        }
    }

    private static final class IntIntMap {
        private static final byte EMPTY = 0;
        private static final byte OCCUPIED = 1;
        private static final double MAX_LOAD = 0.70;

        private int[] keys;
        private int[] values;
        private byte[] states;
        private int size;

        IntIntMap(int expectedEntries) {
            int cap = tableSizeFor(Math.max(16, (int) (expectedEntries / MAX_LOAD) + 1));
            this.keys = new int[cap];
            this.values = new int[cap];
            this.states = new byte[cap];
        }

        boolean containsKey(int key) {
            return findSlot(key) >= 0;
        }

        int getOrDefault(int key, int defaultValue) {
            int slot = findSlot(key);
            return slot >= 0 ? values[slot] : defaultValue;
        }

        void put(int key, int value) {
            if ((size + 1) > keys.length * MAX_LOAD) {
                rehash();
            }
            insert(keys, values, states, key, value, true);
        }

        void forEach(IntIntConsumer consumer) {
            for (int i = 0; i < keys.length; i++) {
                if (states[i] == OCCUPIED) {
                    consumer.accept(keys[i], values[i]);
                }
            }
        }

        private int findSlot(int key) {
            int mask = keys.length - 1;
            int idx = mix(key) & mask;
            while (true) {
                byte state = states[idx];
                if (state == EMPTY) {
                    return -1;
                }
                if (state == OCCUPIED && keys[idx] == key) {
                    return idx;
                }
                idx = (idx + 1) & mask;
            }
        }

        private void insert(int[] kArr, int[] vArr, byte[] sArr, int key, int value, boolean countNew) {
            int mask = kArr.length - 1;
            int idx = mix(key) & mask;
            while (true) {
                byte state = sArr[idx];
                if (state == EMPTY) {
                    kArr[idx] = key;
                    vArr[idx] = value;
                    sArr[idx] = OCCUPIED;
                    if (countNew) {
                        size++;
                    }
                    return;
                }
                if (state == OCCUPIED && kArr[idx] == key) {
                    vArr[idx] = value;
                    return;
                }
                idx = (idx + 1) & mask;
            }
        }

        private void rehash() {
            int newCap = keys.length << 1;
            int[] nextKeys = new int[newCap];
            int[] nextValues = new int[newCap];
            byte[] nextStates = new byte[newCap];

            for (int i = 0; i < keys.length; i++) {
                if (states[i] == OCCUPIED) {
                    insert(nextKeys, nextValues, nextStates, keys[i], values[i], false);
                }
            }
            keys = nextKeys;
            values = nextValues;
            states = nextStates;
        }

        private static int mix(int x) {
            x ^= (x >>> 16);
            x *= 0x7feb352d;
            x ^= (x >>> 15);
            x *= 0x846ca68b;
            x ^= (x >>> 16);
            return x;
        }

        private static int tableSizeFor(int n) {
            int cap = 1;
            while (cap < n) {
                cap <<= 1;
            }
            return cap;
        }
    }

    @FunctionalInterface
    private interface IntIntConsumer {
        void accept(int key, int value);
    }

    private static final class MinHeap {
        private ActorDistance[] data = new ActorDistance[64];
        private int size;
        private final Comparator<ActorDistance> cmp;

        MinHeap(Comparator<ActorDistance> cmp) {
            if (cmp == null) {
                throw new IllegalArgumentException("Comparator shouldn't be NULL");
            }
            this.cmp = cmp;
        }

        int size() {
            return size;
        }

        void offer(ActorDistance value) {
            if (size == data.length) {
                ActorDistance[] next = new ActorDistance[data.length * 2];
                System.arraycopy(data, 0, next, 0, size);
                data = next;
            }
            data[size] = value;
            siftUp(size++);
        }

        ActorDistance poll() {
            if (size == 0) {
                return null;
            }
            ActorDistance top = data[0];
            data[0] = data[--size];
            data[size] = null;
            if (size > 0) {
                siftDown(0);
            }
            return top;
        }

        private void siftUp(int i) {
            ActorDistance v = data[i];
            while (i > 0) {
                int p = (i - 1) >>> 1;
                if (cmp.compare(v, data[p]) >= 0) {
                    break;
                }
                data[i] = data[p];
                i = p;
            }
            data[i] = v;
        }

        private void siftDown(int i) {
            ActorDistance v = data[i];
            int half = size >>> 1;
            while (i < half) {
                int c = (i << 1) + 1;
                int r = c + 1;
                if (r < size && cmp.compare(data[r], data[c]) < 0) {
                    c = r;
                }
                if (cmp.compare(v, data[c]) <= 0) {
                    break;
                }
                data[i] = data[c];
                i = c;
            }
            data[i] = v;
        }
    }

    private static final class FixedArrayList<E> extends AbstractList<E> implements RandomAccess {
        private final E[] elements;

        FixedArrayList(E[] elements) {
            this.elements = elements;
        }

        @Override
        public E get(int index) {
            return elements[index];
        }

        @Override
        public int size() {
            return elements.length;
        }
    }

    public record CentralActor(Actor actor, double averageDistance) {}
    public record ActorDistance(Actor actor, int distance) {

        public ActorDistance {
            if (actor == null || distance < 0) {
                throw new IllegalArgumentException("Invalid actor distance");
            }
        }
    }
}
