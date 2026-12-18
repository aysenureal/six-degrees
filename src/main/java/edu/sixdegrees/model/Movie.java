package edu.sixdegrees.model;

/** Represents a film that joins its cast members in the actor graph.
 * @param id TMDB movie ID
 * @param title movie display title
 * @param year release year
 * Responsible: Ayşenur. */
public record Movie(int id, String title, int year) {
    /** Creates movie metadata.
 * @param id TMDB movie ID;
 * @param title movie title;
 * @param year release year.
 * Responsible: Ayşenur. */
    public Movie { if (id < 0 || title == null || title.isBlank()) throw new IllegalArgumentException("Invalid movie"); }
}
