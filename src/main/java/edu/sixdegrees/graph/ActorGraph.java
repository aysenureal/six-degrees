package edu.sixdegrees.graph;

import edu.sixdegrees.model.*;
import java.util.List;

/** Undirected actor graph backed by custom indexes and movie-labelled adjacency links. Vertices are actor IDs; each shared film is one link.
 * Responsible: Ayşenur. */
public interface ActorGraph {
    /** Gets actor metadata.
 * @param actorId TMDB actor ID.
 * @return actor or null when unknown.
 * Responsible: Ayşenur. */ Actor actor(int actorId);
    /** Gets all neighbors in deterministic ascending actor-ID order.
 * @param actorId vertex to inspect.
 * @return immutable neighbor relation list; empty for an unknown actor.
 * Responsible: Ayşenur. */ List<ActorPair> neighbors(int actorId);
    /** Returns all actor records.
 * @return immutable actor list.
 * Responsible: Ayşenur. */ List<Actor> actors();
    /** Counts vertices.
 * @return actor count.
 * Responsible: Ayşenur. */ int vertexCount();
    /** Counts distinct undirected actor pairs, regardless of how many movies they share.
 * @return edge count.
 * Responsible: Ayşenur. */ long edgeCount();
}
