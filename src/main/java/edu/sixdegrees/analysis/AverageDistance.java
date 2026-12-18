package edu.sixdegrees.analysis;

/** Mean shortest-path distance from a center actor over reachable other actors.
 * @param meanDistance average number of links, or zero when none are reachable
 * @param reachableActorCount reachable non-center vertices
 * @param unreachableActorCount unreachable vertices excluding center
 * Responsible: Fatıma. */
public record AverageDistance(double meanDistance,int reachableActorCount,int unreachableActorCount) {
    /** Stores the computed mean and population counts.
 * @param meanDistance arithmetic mean link distance, or 0 when none are reachable;
 * @param reachableActorCount reachable actors excluding center;
 * @param unreachableActorCount graph vertices excluding center with no path.
 * Responsible: Fatıma. */
    public AverageDistance { if(!Double.isFinite(meanDistance)||meanDistance<0||reachableActorCount<0||unreachableActorCount<0) throw new IllegalArgumentException("Invalid distance summary"); }
}
