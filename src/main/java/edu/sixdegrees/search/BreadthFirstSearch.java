package edu.sixdegrees.search;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ChainResult;

/** FIFO breadth-first shortest path search; expand whole layers implicitly by FIFO order.
 * Responsible: Tuna. */
public final class BreadthFirstSearch implements PathFinder {
    /** Creates the BFS strategy.
 * Responsible: Tuna. */ public BreadthFirstSearch(){}
    /** {@inheritDoc} Visit each actor once; record predecessor actor and connecting movie at discovery. Count a vertex when removed from the frontier.
 * Responsible: Tuna. */ public ChainResult findPath(ActorGraph graph,int sourceActorId,int targetActorId){throw new UnsupportedOperationException("TODO: implement BFS with CustomQueue");}
}
