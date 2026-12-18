package edu.sixdegrees.analysis;

/** One measured algorithm run.
 * @param algorithm stable strategy label
 * @param expandedNodes number of removed frontier vertices
 * @param chainLength link count, or -1 when no path was found
 * @param elapsedNanos elapsed nanoseconds
 * Responsible: Fatıma. */
public record SearchMetrics(String algorithm, int expandedNodes, int chainLength, long elapsedNanos) {
    /** Validates run metrics.
 * @param algorithm display name;
 * @param expandedNodes removed frontier vertices;
 * @param chainLength found link count or -1 if absent;
 * @param elapsedNanos duration.
 * Responsible: Fatıma. */
    public SearchMetrics { if (algorithm == null || expandedNodes < 0 || chainLength < -1 || elapsedNanos < 0) throw new IllegalArgumentException("Invalid metrics"); }
}
