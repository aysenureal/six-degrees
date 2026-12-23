package edu.sixdegrees.model;


public record Movie(int id, String title, int year) {

    public Movie {
        if (id < 0 || year <= 0 || title == null || title.isBlank()) {
            throw new IllegalArgumentException("Invalid movie");
        }

        title = title.strip();
    }
}
