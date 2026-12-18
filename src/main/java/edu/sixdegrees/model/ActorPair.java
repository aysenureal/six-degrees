package edu.sixdegrees.model;

/** An undirected co-starring relation annotated by the movie that connects two actors.
 * @param firstActorId one endpoint actor ID
 * @param secondActorId the other endpoint actor ID
 * @param movieId shared movie ID
 * @param movieTitle shared movie title
 * Responsible: Ayşenur. */
public record ActorPair(int firstActorId, int secondActorId, int movieId, String movieTitle) {
    /** Creates an actor-to-actor link.
 * @param firstActorId first actor key;
 * @param secondActorId other actor key;
 * @param movieId shared movie key;
 * @param movieTitle shared movie label.
 * Responsible: Ayşenur. */
    public ActorPair { if (firstActorId == secondActorId || movieTitle == null) throw new IllegalArgumentException("Invalid actor pair"); }
}
