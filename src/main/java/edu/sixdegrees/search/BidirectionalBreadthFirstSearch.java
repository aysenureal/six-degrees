package edu.sixdegrees.search;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ChainResult;

/** Two-frontier BFS that expands complete layers from source and target, choosing a shortest meeting chain.
 * Responsible: Tuna. */
public final class BidirectionalBreadthFirstSearch implements PathFinder {
    /** Creates the bidirectional BFS strategy.
 * Responsible: Tuna. */ public BidirectionalBreadthFirstSearch(){}
    /** Expands one complete layer from the smaller current frontier, records both predecessor maps and joins them at the best meeting actor.
 * @see PathFinder#findPath
 * Responsible: Tuna. */ public ChainResult findPath(edu.sixdegrees.graph.ActorGraph graph,int sourceActorId,int targetActorId){throw new UnsupportedOperationException("TODO: implement bidirectional BFS with CustomQueue");}
}
