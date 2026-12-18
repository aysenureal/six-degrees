package edu.sixdegrees.model;

import java.util.List;

/** Immutable result of a search; actorIds and movieTitles describe the same ordered chain.
 * @param actorIds ordered actor IDs, or empty when no path exists
 * @param movieTitles one connecting title for each consecutive actor pair
 * @param expandedNodes number of removed frontier vertices
 * @param elapsedNanos measured duration in nanoseconds
 * Responsible: Tuna. */
public record ChainResult(List<Integer> actorIds, List<String> movieTitles, int expandedNodes, long elapsedNanos) {
    /** Copies result paths and records metrics.
 * @param actorIds ordered actor IDs from source through target;
 * @param movieTitles connecting movie per consecutive actor pair;
 * @param expandedNodes number of removed frontier vertices;
 * @param elapsedNanos measured search duration.
 * @throws IllegalArgumentException for inconsistent paths or negative metrics.
 * Responsible: Tuna. */
    public ChainResult { actorIds = List.copyOf(actorIds); movieTitles = List.copyOf(movieTitles); if (expandedNodes < 0 || elapsedNanos < 0 || (!actorIds.isEmpty() && movieTitles.size() != actorIds.size() - 1)) throw new IllegalArgumentException("Invalid chain result"); }
    /** Reports whether a path was found.
 * @return true when actorIds contains a path, including a zero-link same-actor path.
 * Responsible: Tuna. */
    public boolean found() { return !actorIds.isEmpty(); }
    /** Returns the number of actor-to-actor links.
 * @return zero for an empty path or a one-actor path.
 * Responsible: Tuna. */
    public int linkCount() { return Math.max(0, actorIds.size() - 1); }
}
