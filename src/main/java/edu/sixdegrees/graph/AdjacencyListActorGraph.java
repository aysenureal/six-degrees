package edu.sixdegrees.graph;

import edu.sixdegrees.model.*;
import edu.sixdegrees.collections.CustomHashTable;
import java.util.Collection;
import java.util.List;
import edu.sixdegrees.collections.CustomArrayList;
import java.util.Comparator;

public final class AdjacencyListActorGraph implements ActorGraph {
    private CustomHashTable<Actor> actorIndex;
    private CustomHashTable<List<ActorPair>> adjacency;
    private final List<Actor> actorList;
    private long edgeCount;

    public AdjacencyListActorGraph() {
        actorIndex = new CustomHashTable<>(16);
        adjacency = new CustomHashTable<>(16);
        actorList = new CustomArrayList<>();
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
        actorIndex = new CustomHashTable<>(16);
        adjacency = new CustomHashTable<>(16);
        actorList.clear();
        edgeCount = 0;
        
        List<Credit> sortedCredits = new CustomArrayList<>(credits);
        List<Credit> filteredCredits = new CustomArrayList<>();
    
        for (int i = 0; i < sortedCredits.size(); i++) {
            Credit credit = sortedCredits.get(i);
            if (credit.year() > minimumYearExclusive) {
                filteredCredits.add(credit);
            }
        }
    
        filteredCredits.sort(Comparator.comparingInt(Credit::movieId)
                .thenComparingInt(Credit::billingOrder)
                .thenComparingInt(Credit::actorId));
    
        for (int i = 0; i < filteredCredits.size(); i++) {
            Credit credit = filteredCredits.get(i);
            int actorId = credit.actorId();
    
            if (!actorIndex.containsKey(actorId)) {
                Actor actor = new Actor(actorId, credit.actorName());
                actorIndex.put(actorId, actor);
                actorList.add(actor);
                adjacency.put(actorId, new CustomArrayList<>());
            }
        }
    
        int start = 0;
        while (start < filteredCredits.size()) {
            int movieId = filteredCredits.get(start).movieId();
            int end = start;
    
            while (end < filteredCredits.size() && filteredCredits.get(end).movieId() == movieId) {
                end++;
            }
    
            List<Integer> movieActorIds = new CustomArrayList<>();
    
            for (int i = start; i < end; i++) {
                Credit credit = filteredCredits.get(i);
                int actorId = credit.actorId();
    
                if (!movieActorIds.contains(actorId)) { movieActorIds.add(actorId); }
            }
    
            for (int i = 0; i < movieActorIds.size(); i++) {
                int firstActorId = movieActorIds.get(i);
    
                for (int j = i + 1; j < movieActorIds.size(); j++) {
                    int secondActorId = movieActorIds.get(j);
                    boolean isNewEdge = true;
                    List<ActorPair> existingPairs = adjacency.get(firstActorId);
    
                    for (ActorPair existingPair : existingPairs) {
                        int otherActorId = existingPair.firstActorId() == firstActorId ? existingPair.secondActorId() : existingPair.firstActorId();
                        if (otherActorId == secondActorId) {
                            isNewEdge = false;
                            break;
                        }
                    }
                    if (isNewEdge) {
                        edgeCount++;
                        ActorPair pair = new ActorPair(firstActorId, secondActorId, movieId, filteredCredits.get(start).movieTitle());
                        adjacency.get(firstActorId).add(pair);
                        adjacency.get(secondActorId).add(pair);
                    }
                }
            }
    
            start = end;
        }
        actorList.sort(Comparator.comparingInt(Actor::id));
    }

    public Actor actor(int actorId) {
        return actorIndex.get(actorId);
    }

    public List<ActorPair> neighbors(int actorId) {
        List<ActorPair> pairs = adjacency.get(actorId);
        if (pairs == null) {
        return List.of();
        }
        List<ActorPair> result = new CustomArrayList<>(pairs);
        result.sort(Comparator
                .comparingInt((ActorPair pair) ->
                    pair.firstActorId() == actorId
                        ? pair.secondActorId()
                        : pair.firstActorId())
                .thenComparingInt(ActorPair::movieId));
        
        return List.copyOf(result);
    }

    public List<Actor> actors() {
        return List.copyOf(actorList);
    }

    public int vertexCount() {
        return actorList.size();
    }

    public long edgeCount() {
        return edgeCount;
    }
}
