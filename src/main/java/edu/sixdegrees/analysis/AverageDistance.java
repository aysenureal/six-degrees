package edu.sixdegrees.analysis;

public record AverageDistance(
        double meanDistance,
        int reachableActorCount,
        int unreachableActorCount) {

    public AverageDistance {
        if (!Double.isFinite(meanDistance)
                || meanDistance < 0
                || reachableActorCount < 0
                || unreachableActorCount < 0) {

            throw new IllegalArgumentException(
                    "Invalid distance summary");
        }
    }
}
