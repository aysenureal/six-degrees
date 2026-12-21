package edu.sixdegrees.graph;

import edu.sixdegrees.model.*;
import edu.sixdegrees.collections.CustomHashTable;
import java.util.Collection;
import java.util.List;
import java.util.ArrayList;

public final class AdjacencyListActorGraph implements ActorGraph {
    private final CustomHashTable<Actor> actorIndex;
    private final CustomHashTable<List<ActorPair>> adjacency;
    private final List<Actor> actorList;
    private long edgeCount;

    public AdjacencyListActorGraph() {
        actorIndex = new CustomHashTable<>(16);
        adjacency = new CustomHashTable<>(16);
        actorList = new ArrayList<>();
        edgeCount = 0;
    }

    public void build(Collection<Credit> credits) {
        if (credits == null) {
            throw new IllegalArgumentException();
        }
        build(credits, 0);
    }

    public void build(Collection<Credit> credits, int minimumYearExclusive) {
        if (credits == null || minimumYearExclusive < 0) {
            throw new IllegalArgumentException();
        }

        List<Credit> sortedCredits = new ArrayList<>(credits);
    }

    public Actor actor(int actorId) {
        return null;
    }

    public List<ActorPair> neighbors(int actorId) {
        return null;
    }

    public List<Actor> actors() {
        return null;
    }

    public int vertexCount() {
        return 0;
    }

    public long edgeCount() {
        return 0;
    }
}
