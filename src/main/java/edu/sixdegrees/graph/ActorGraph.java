package edu.sixdegrees.search;

import edu.sixdegrees.graph.ActorGraph;

public final class BfsPathFinder implements PathFinder {
    @Override
    public SearchResult findPath(ActorGraph graph, int sourceId, int targetId) {
        if (graph == null || !graph.containsActor(sourceId) || !graph.containsActor(targetId)) {
            return new SearchResult(false, 0, -1, new int[0], new String[0]);
        }
        if (sourceId == targetId) {
            return new SearchResult(true, 0, 0, new int[] {sourceId}, new String[0]);
        }

        int cap = Math.max(1024, graph.actorCount() * 2);
        while ((cap & (cap - 1)) != 0) cap = Integer.highestOneBit(cap) << 1;

        int[] keys = new int[cap];
        int[] parent = new int[cap];
        String[] edgeMovie = new String[cap];
        byte[] used = new byte[cap];

        int[] queue = new int[Math.max(1024, graph.actorCount())];
        int head = 0, tail = 0;

        putNode(keys, parent, edgeMovie, used, sourceId, -1, null);
        queue[tail++] = sourceId;
        int expanded = 0;

        while (head < tail) {
            int curr = queue[head++];
            expanded++;

            ActorGraph.Edge[] edges = graph.edges(curr);
            for (int i = 0; i < edges.length; i++) {
                int nxt = edges[i].neighborId();
                if (findSlot(keys, used, nxt) >= 0) continue;
                putNode(keys, parent, edgeMovie, used, nxt, curr, edges[i].movieLabel());

                if (nxt == targetId) {
                    return reconstruct(keys, parent, edgeMovie, used, sourceId, targetId, expanded);
                }
                if (tail == queue.length) {
                    int[] grown = new int[queue.length * 2];
                    System.arraycopy(queue, 0, grown, 0, queue.length);
                    queue = grown;
                }
                queue[tail++] = nxt;
            }
        }

        return new SearchResult(false, expanded, -1, new int[0], new String[0]);
    }

    private static SearchResult reconstruct(
            int[] keys, int[] parent, String[] edgeMovie, byte[] used,
            int sourceId, int targetId, int expanded) {
        int[] revActors = new int[64];
        String[] revMovies = new String[64];
        int len = 0;

        int curr = targetId;
        while (curr != sourceId) {
            int slot = findSlot(keys, used, curr);
            revActors[len] = curr;
            revMovies[len] = edgeMovie[slot];
            len++;
            curr = parent[slot];
        }

        int[] actors = new int[len + 1];
        String[] movies = new String[len];
        actors[0] = sourceId;
        for (int i = 0; i < len; i++) {
            actors[i + 1] = revActors[len - 1 - i];
            movies[i] = revMovies[len - 1 - i];
        }
        return new SearchResult(true, expanded, len, actors, movies);
    }

    private static int findSlot(int[] keys, byte[] used, int key) {
        int mask = keys.length - 1;
        int idx = mix(key) & mask;
        while (true) {
            if (used[idx] == 0) return -1;
            if (keys[idx] == key) return idx;
            idx = (idx + 1) & mask;
        }
    }

    private static void putNode(int[] keys, int[] parent, String[] edgeMovie, byte[] used,
                                int key, int p, String movie) {
        int mask = keys.length - 1;
        int idx = mix(key) & mask;
        while (used[idx] == 1 && keys[idx] != key) idx = (idx + 1) & mask;
        used[idx] = 1;
        keys[idx] = key;
        parent[idx] = p;
        edgeMovie[idx] = movie;
    }

    private static int mix(int x) {
        x ^= (x >>> 16);
        x *= 0x7feb352d;
        x ^= (x >>> 15);
        x *= 0x846ca68b;
        x ^= (x >>> 16);
        return x;
    }
}
