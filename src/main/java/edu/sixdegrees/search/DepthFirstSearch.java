package edu.sixdegrees.search;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ChainResult;

/** LIFO depth-first traversal used for comparison; its returned chain is not guaranteed shortest.
 * Responsible: Tuna. */
public final class DepthFirstSearch implements PathFinder {
    /** Creates the DFS strategy.
 * Responsible: Tuna. */ public DepthFirstSearch(){}
    /** Searches until target discovery, recording predecessor links for reconstruction. Neighbor iteration order must be deterministic.
 * @see PathFinder#findPath
 * Responsible: Tuna. */ public ChainResult findPath(ActorGraph graph,int sourceActorId,int targetActorId){throw new UnsupportedOperationException("TODO: implement DFS with CustomStack");}
}
