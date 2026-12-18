package edu.sixdegrees.model;

/** One actor's credit in one movie, including original cast billing order.
 * @param movieId TMDB movie ID
 * @param movieTitle movie display title
 * @param year release year
 * @param actorId TMDB actor ID
 * @param actorName display name
 * @param billingOrder zero-based cast billing order
 * Responsible: Ayşenur. */
public record Credit(int movieId, String movieTitle, int year, int actorId, String actorName, int billingOrder) {
    /** Creates a parsed credit row.
 * @param movieId movie key;
 * @param movieTitle movie label;
 * @param year release year;
 * @param actorId actor key;
 * @param actorName actor label;
 * @param billingOrder cast order.
 * Responsible: Ayşenur. */
    public Credit { if (movieId < 0 || actorId < 0 || billingOrder < 0 || movieTitle == null || actorName == null) throw new IllegalArgumentException("Invalid credit"); }
}
