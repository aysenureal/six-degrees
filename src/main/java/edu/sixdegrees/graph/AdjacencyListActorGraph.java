package edu.sixdegrees.graph;

import edu.sixdegrees.model.Credit;
import edu.sixdegrees.model.*;
import java.util.Collection;
import java.util.List;

/** Mutable build-time adjacency-list graph; freeze or expose only read-only views after construction.
 * Responsible: Ayşenur. */
public final class AdjacencyListActorGraph implements ActorGraph {
    /** Creates an empty graph.
 * Responsible: Ayşenur. */ public AdjacencyListActorGraph(){throw new UnsupportedOperationException("TODO: implement graph storage");}
    /** Adds credits, creating one undirected relation for each distinct actor pair per movie.
 * @param credits rows for a single dataset load; duplicate actor/movie rows must not create duplicate links.
 * @throws IllegalArgumentException for null input.
 * Responsible: Ayşenur. */ public void build(Collection<Credit> credits){throw new UnsupportedOperationException("TODO: build adjacency lists and custom indexes");}
    /** Adds only credits from movies released strictly after the cutoff; pass 0 to include every dated movie in the provided dataset.
 * @param credits complete parsed rows;
 * @param minimumYearExclusive exclusive lower year bound (the experiment uses 2010, 2000, and 0).
 * @throws IllegalArgumentException for null credits or negative cutoff.
 * Responsible: Ayşenur. */ public void build(Collection<Credit> credits,int minimumYearExclusive){throw new UnsupportedOperationException("TODO: build graph with release-year filter");}
    /** {@inheritDoc}
 * Responsible: Ayşenur. */ public Actor actor(int actorId){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Ayşenur. */ public List<ActorPair> neighbors(int actorId){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Ayşenur. */ public List<Actor> actors(){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Ayşenur. */ public int vertexCount(){throw new UnsupportedOperationException("TODO");}
    /** {@inheritDoc}
 * Responsible: Ayşenur. */ public long edgeCount(){throw new UnsupportedOperationException("TODO");}
}
