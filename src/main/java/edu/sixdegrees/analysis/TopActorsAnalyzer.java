package edu.sixdegrees.analysis;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.Actor;
import java.util.List;

/** Computes Kevin Bacon numbers via BFS and ranks the ten closest reachable actors.
 * Responsible: Fatıma. */
public final class TopActorsAnalyzer {
    /** Creates the analyzer.
 * Responsible: Fatıma. */ public TopActorsAnalyzer(){}
    /** Returns up to ten distinct reachable actors ranked by link distance, then actor name, then ID.
 * @param graph graph to traverse;
 * @param centerActorId center actor ID.
 * @return immutable ranked actors, excluding the center.
 * @throws IllegalArgumentException if center is unknown.
 * Responsible: Fatıma. */ public List<ActorDistance> topTen(ActorGraph graph,int centerActorId){throw new UnsupportedOperationException("TODO: BFS distances and custom priority queue ranking");}
    /** Computes the mean shortest distance from the center across all reachable non-center vertices, and counts unreachable vertices separately.
 * @param graph graph to traverse;
 * @param centerActorId center actor ID.
 * @return mean and reachable/unreachable counts; mean is zero if no other actor is reachable.
 * @throws IllegalArgumentException if graph is null or center is unknown.
 * Responsible: Fatıma. */ public AverageDistance averageDistance(ActorGraph graph,int centerActorId){throw new UnsupportedOperationException("TODO: calculate average Bacon distance");}
    /** One actor and its shortest distance from the center.
 * @param actor actor metadata
 * @param distance non-negative number of co-star links
 * Responsible: Fatıma. */ public record ActorDistance(Actor actor,int distance) { /**
 * One actor and its shortest distance from the center.
 * @param actor actor metadata;
 * @param distance non-negative number of co-star links.
 * Responsible: Fatıma. */ public ActorDistance { if(actor==null||distance<0) throw new IllegalArgumentException("Invalid actor distance"); } }
}
