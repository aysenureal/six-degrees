package edu.sixdegrees.model;

public record ActorPair(int firstActorId, int secondActorId, int movieId, String movieTitle) {

    public ActorPair {
        if (firstActorId < 0 || secondActorId < 0 || movieId < 0) {
            throw new IllegalArgumentException("IDs must be non-negative");
        }
        if (firstActorId == secondActorId) {
            throw new IllegalArgumentException("Self-loops are not allowed: " + firstActorId);
        }
        if (movieTitle == null || movieTitle.isBlank()) {
            throw new IllegalArgumentException("Movie title must not be blank");
        }
        movieTitle = movieTitle.strip();
    }


    public ActorPair canonical() {
        return firstActorId <= secondActorId
                ? this
                : new ActorPair(secondActorId, firstActorId, movieId, movieTitle);
    }

    public int otherActorId(int actorId) {
        if (actorId == firstActorId) {
            return secondActorId;
        }
        if (actorId == secondActorId) {
            return firstActorId;
        }
        throw new IllegalArgumentException("Actor " + actorId + " is not part of " + this);
    }
}
