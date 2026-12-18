package edu.sixdegrees.analysis;

/** Deterministic source-target query used by the comparative experiment.
 * @param sourceActorId starting actor ID
 * @param targetActorId target actor ID
 * Responsible: Fatıma. */
public record ActorQueryPair(int sourceActorId,int targetActorId) {
    /** Validates query endpoints.
 * @param sourceActorId starting actor ID;
 * @param targetActorId target actor ID.
 * Responsible: Fatıma. */ public ActorQueryPair { if(sourceActorId<0||targetActorId<0) throw new IllegalArgumentException("Invalid actor query"); }
}
