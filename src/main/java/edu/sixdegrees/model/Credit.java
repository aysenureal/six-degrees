package edu.sixdegrees.model;

public record Credit(
        int movieId,
        String movieTitle,
        int year,
        int actorId,
        String actorName,
        int billingOrder) {

    public Credit {
        if (movieId < 0
                || actorId < 0
                || billingOrder < 0
                || year <= 0
                || movieTitle == null
                || movieTitle.isBlank()
                || actorName == null
                || actorName.isBlank()) {

            throw new IllegalArgumentException("Invalid credit");
        }

        movieTitle = movieTitle.strip();
        actorName = actorName.strip();
    }
}
