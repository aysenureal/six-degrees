package edu.sixdegrees.search;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ChainResult;

/** Common unweighted shortest-path search contract. Source equals target yields a zero-link result; unknown IDs and unreachable targets yield an empty path.
 * Responsible: Tuna. */
public interface PathFinder {
    /** Finds a shortest actor chain under this algorithm's traversal strategy.
 * @param graph immutable actor graph;
 * @param sourceActorId starting vertex;
 * @param targetActorId target vertex.
 * @return shortest chain with connecting movie labels and search metrics, or empty-path result if unreachable.
 * @throws IllegalArgumentException for null graph or unknown endpoint.
 * Responsible: Tuna. */
    ChainResult findPath(ActorGraph graph, int sourceActorId, int targetActorId);
}
