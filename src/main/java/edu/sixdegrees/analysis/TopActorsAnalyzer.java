package edu.sixdegrees.analysis;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.Actor;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Queue;


public final class TopActorsAnalyzer {
    private static final int TOP_LIMIT = 10;

    private static final Comparator<ActorDistance> RANK_ORDER = Comparator
            .comparingInt(ActorDistance::distance)
            .thenComparing(ad -> ad.actor().name(), Comparator.nullsLast(String::compareToIgnoreCase))
            .thenComparingInt(ad -> ad.actor().id());


    public TopActorsAnalyzer() {}

    public List<ActorDistance> topTen(ActorGraph graph, int centerActorId) {
        Map<Integer, Integer> distances = computeBfsDistances(graph, centerActorId);

        MinHeap pq = new MinHeap(RANK_ORDER);
        for (Map.Entry<Integer, Integer> entry : distances.entrySet()) {
            int actorId = entry.getKey();
            if (actorId == centerActorId) {
                continue;
            }
            Actor actor = graph.actor(actorId);
            if (actor != null) {
                pq.offer(new ActorDistance(actor, entry.getValue()));
            }
        }

        int limit = Math.min(TOP_LIMIT, pq.size());
        List<ActorDistance> result = new ArrayList<>(limit);
        for (int i = 0; i < limit; i++) {
            result.add(pq.poll());
        }
        return Collections.unmodifiableList(result);
    }


    public AverageDistance averageDistance(ActorGraph graph, int centerActorId) {
        Map<Integer, Integer> distances = computeBfsDistances(graph, centerActorId);

        int reachableNonCenter = 0;
        long distanceSum = 0L;
        for (Map.Entry<Integer, Integer> entry : distances.entrySet()) {
            if (entry.getKey() != centerActorId) {
                reachableNonCenter++;
                distanceSum += entry.getValue();
            }
        }

        int unreachableNonCenter = Math.max(0, (graph.actorCount() - 1) - reachableNonCenter);
        double mean = reachableNonCenter == 0 ? 0.0 : (double) distanceSum / reachableNonCenter;
        return new AverageDistance(mean, reachableNonCenter, unreachableNonCenter);
    }

    private Map<Integer, Integer> computeBfsDistances(ActorGraph graph, int centerActorId) {
        if (graph == null) {
            throw new IllegalArgumentException("graph must not be null");
        }
        if (!graph.containsActor(centerActorId)) {
            throw new IllegalArgumentException("Unknown center actor ID: " + centerActorId);
        }

        Map<Integer, Integer> dist = new HashMap<>();
        Queue<Integer> queue = new ArrayDeque<>();

        dist.put(centerActorId, 0);
        queue.add(centerActorId);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            int nextDist = dist.get(current) + 1;
            for (int neighborId : graph.neighbors(current)) {
                if (!dist.containsKey(neighborId)) {
                    dist.put(neighborId, nextDist);
                    queue.add(neighborId);
                }
            }
        }
        return dist;
    }

    private static final class MinHeap {
        private ActorDistance[] data = new ActorDistance[64];
        private int size;
        private final Comparator<ActorDistance> cmp;

        MinHeap(Comparator<ActorDistance> cmp) {
            this.cmp = Objects.requireNonNull(cmp);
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


    public record ActorDistance(Actor actor, int distance) {

        public ActorDistance {
            if (actor == null || distance < 0) {
                throw new IllegalArgumentException("Invalid actor distance");
            }
        }
    }
}
