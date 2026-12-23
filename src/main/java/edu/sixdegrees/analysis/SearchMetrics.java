package edu.sixdegrees.analysis;

public record SearchMetrics(
        String algorithm,
        int expandedNodes,
        int chainLength,
        long elapsedNanos) {
    public SearchMetrics {
        if (algorithm == null || algorithm.isBlank()) {
            throw new IllegalArgumentException("Algorithm must not be blank");
        }
        if (expandedNodes < 0 || elapsedNanos < 0) {
            throw new IllegalArgumentException("Invalid metrics");
        }
    }
}
