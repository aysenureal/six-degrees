package edu.sixdegrees.analysis;

public record ActorQueryPair(
        int sourceActorId,
        int targetActorId) {


    public ActorQueryPair {
        if (sourceActorId < 0 || targetActorId < 0) {
            throw new IllegalArgumentException(
                    "Invalid actor query");
        }
    }
}
