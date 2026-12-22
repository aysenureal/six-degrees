package edu.sixdegrees.model;

public record Actor(int id, String name) {

    public Actor {
        if (id < 0 || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Invalid actor");
        }
    }
}
