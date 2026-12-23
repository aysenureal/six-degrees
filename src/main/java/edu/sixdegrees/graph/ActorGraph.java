package edu.sixdegrees.graph;

import edu.sixdegrees.model.Actor;
import edu.sixdegrees.model.ActorPair;
import java.util.List;

/** Read-only actor graph contract used by search and analysis components. */
public interface ActorGraph {
    Actor actor(int actorId);

    List<ActorPair> neighbors(int actorId);

    List<Actor> actors();

    int vertexCount();

    long edgeCount();

    default boolean containsActor(int actorId) {
        return actor(actorId) != null;
    }

    default int actorCount() {
        return vertexCount();
    }
}
