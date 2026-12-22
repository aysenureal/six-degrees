package edu.sixdegrees.analysis;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.search.PathFinder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public final class ExperimentRunner {
    public ExperimentRunner() {}
    public List<SearchMetrics> run(
            ActorGraph graph,
            List<PathFinder> algorithms,
            List<int[]> pairs,
            int repetitions) {
        Objects.requireNonNull(graph, "graph must not be null");
        if (algorithms == null || algorithms.isEmpty()) {
            throw new IllegalArgumentException("algorithms must not be null or empty");
        }
        if (pairs == null || pairs.isEmpty()) {
            throw new IllegalArgumentException("pairs must not be null or empty");
        }
        if (repetitions < 1) {
            throw new IllegalArgumentException("repetitions must be at least 1");
        }

        List<SearchMetrics> results = new ArrayList<>(algorithms.size() * pairs.size() * repetitions);

        for (PathFinder algorithm : algorithms) {
            Objects.requireNonNull(algorithm, "algorithm must not be null");
            String algorithmName = algorithm.getClass().getSimpleName();

            for (int[] pair : pairs) {
                validatePair(pair);
                int sourceId = pair[0];
                int targetId = pair[1];

                // Warm-up run (excluded from recorded metrics)
                algorithm.findPath(graph, sourceId, targetId);

                for (int rep = 0; rep < repetitions; rep++) {
                    long startNs = System.nanoTime();
                    var searchResult = algorithm.findPath(graph, sourceId, targetId);
                    long elapsedNs = System.nanoTime() - startNs;

                    boolean found = searchResult != null && searchResult.found();
                    int expandedNodes = searchResult != null ? searchResult.expandedNodes() : 0;
                    int chainLength = found ? searchResult.chainLength() : -1;

                    results.add(new SearchMetrics(
                            algorithmName,
                            sourceId,
                            targetId,
                            rep,
                            found,
                            elapsedNs,
                            expandedNodes,
                            chainLength
                    ));
                }
            }
        }

        return Collections.unmodifiableList(results);
    }

    public String summarize(List<SearchMetrics> samples) {
        if (samples == null || samples.isEmpty()) {
            throw new IllegalArgumentException("samples must not be null or empty");
        }

        int total = samples.size();
        int successes = 0;
        int failures = 0;

        double[] runtimesMs = new double[total];
        double[] expandedNodes = new double[total];
        List<Double> successfulChainLengths = new ArrayList<>(total);

        String algorithmName = samples.get(0).algorithmName();

        for (int i = 0; i < total; i++) {
            SearchMetrics m = samples.get(i);
            runtimesMs[i] = m.elapsedNanos() / 1_000_000.0;
            expandedNodes[i] = m.expandedNodes();

            if (m.found()) {
                successes++;
                successfulChainLengths.add((double) m.chainLength());
            } else {
                failures++;
            }
        }

        double meanRuntimeMs = mean(runtimesMs);
        double medianRuntimeMs = median(runtimesMs);
        double meanExpanded = mean(expandedNodes);
        double medianExpanded = median(expandedNodes);

        String chainSummary;
        if (successfulChainLengths.isEmpty()) {
            chainSummary = "chainLength(found): n/a (all failed)";
        } else {
            double[] chainArr = toArray(successfulChainLengths);
            chainSummary = String.format(
                    "chainLength(found): mean=%.2f, median=%.2f",
                    mean(chainArr),
                    median(chainArr)
            );
        }

        return String.format(
                "%s | n=%d (ok=%d, fail=%d) | runtimeMs: mean=%.3f, median=%.3f | expanded: mean=%.1f, median=%.1f | %s",
                algorithmName,
                total,
                successes,
                failures,
                meanRuntimeMs,
                medianRuntimeMs,
                meanExpanded,
                medianExpanded,
                chainSummary
        );
    }

    private static void validatePair(int[] pair) {
        if (pair == null || pair.length != 2) {
            throw new IllegalArgumentException("each pair must contain exactly [sourceId, targetId]");
        }
    }

    private static double mean(double[] values) {
        double sum = 0.0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.length;
    }

    private static double median(double[] values) {
        double[] copy = Arrays.copyOf(values, values.length);
        Arrays.sort(copy);
        int mid = copy.length / 2;
        if (copy.length % 2 == 0) {
            return (copy[mid - 1] + copy[mid]) / 2.0;
        }
        return copy[mid];
    }

    private static double[] toArray(List<Double> list) {
        double[] arr = new double[list.size()];
        for (int i = 0; i < list.size(); i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }
}
