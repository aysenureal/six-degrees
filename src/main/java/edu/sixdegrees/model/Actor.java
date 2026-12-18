package edu.sixdegrees.model;

/** Represents one actor vertex. Actor identity is the dataset's numeric actor ID.
 * @param id stable TMDB actor ID
 * @param name display name, which is not guaranteed to be unique
 * Responsible: Ayşenur. */
public record Actor(int id, String name) {
    /** Creates an actor value.
 * @param id stable TMDB actor ID;
 * @param name display name.
 * @throws IllegalArgumentException when id is negative or name is blank.
 * Responsible: Ayşenur. */
    public Actor { if (id < 0 || name == null || name.isBlank()) throw new IllegalArgumentException("Invalid actor"); }
}
