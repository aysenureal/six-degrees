package edu.sixdegrees.analysis;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.search.PathFinder;
import java.util.AbstractList;
import java.util.List;
import java.util.RandomAccess;

public final class ExperimentRunner {
    public ExperimentRunner() {}

    public List<SearchMetrics> run(
            ActorGraph graph,
            List<PathFinder> algorithms,
            List<ActorQueryPair> pairs,
            int repetitions) {
        if (graph == null) {
            throw new IllegalArgumentException("graph must not be null");
        }
        if (algorithms == null || algorithms.isEmpty()) {
            throw new IllegalArgumentException("algorithms must not be null or empty");
        }
        if (pairs == null || pairs.isEmpty()) {
            throw new IllegalArgumentException("pairs must not be null or empty");
        }
        if (repetitions < 1) {
            throw new IllegalArgumentException("repetitions must be at least 1");
        }

        int totalRows = algorithms.size() * pairs.size() * repetitions;
        SearchMetrics[] buffer = new SearchMetrics[totalRows];
        int outIdx = 0;

        for (int a = 0; a < algorithms.size(); a++) {
            PathFinder algorithm = algorithms.get(a);
            if (algorithm == null) {
                throw new IllegalArgumentException("algorithm must not be null");
            }
            String algorithmName = algorithm.getClass().getSimpleName();

            for (int p = 0; p < pairs.size(); p++) {
                ActorQueryPair pair = pairs.get(p);
                if (pair == null) {
                    throw new IllegalArgumentException("pair must not be null");
                }
                int sourceId = pair.sourceActorId();
                int targetId = pair.targetActorId();

                // Warm-up run (excluded from recorded metrics)
                algorithm.findPath(graph, sourceId, targetId);

                for (int rep = 0; rep < repetitions; rep++) {
                    long startNs = System.nanoTime();
                    var result = algorithm.findPath(graph, sourceId, targetId);
                    long elapsedNs = System.nanoTime() - startNs;

                    int expandedNodes = result != null ? result.expandedNodes() : 0;
                    int chainLength = (result != null && result.found()) ? result.chainLength() : -1;

                    buffer[outIdx++] = new SearchMetrics(
                            algorithmName,
                            expandedNodes,
                            chainLength,
                            elapsedNs
                    );
                }
            }
        }

        return new FixedArrayList<>(buffer);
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
        int[] foundChains = new int[total];

        String algorithmName = samples.get(0).algorithm();

        for (int i = 0; i < total; i++) {
            SearchMetrics m = samples.get(i);
            if (m == null) {
                throw new IllegalArgumentException("sample must not be null");
            }
            runtimesMs[i] = m.elapsedNanos() / 1_000_000.0;
            expandedNodes[i] = m.expandedNodes();

            if (m.chainLength() >= 0) {
                foundChains[successes++] = m.chainLength();
            } else {
                failures++;
            }
        }

        String chainSummary;
        if (successes == 0) {
            chainSummary = "chainLength(found): n/a (all failed)";
        } else {
            double[] chainCopy = new double[successes];
            for (int i = 0; i < successes; i++) {
                chainCopy[i] = foundChains[i];
            }
            chainSummary = String.format(
                    "chainLength(found): mean=%.2f, median=%.2f",
                    mean(chainCopy),
                    median(chainCopy)
            );
        }

        return String.format(
                "%s | n=%d (ok=%d, fail=%d) | runtimeMs: mean=%.3f, median=%.3f | expanded: mean=%.1f, median=%.1f | %s",
                algorithmName,
                total,
                successes,
                failures,
                mean(runtimesMs),
                median(runtimesMs),
                mean(expandedNodes),
                median(expandedNodes),
                chainSummary
        );
    }

    private static double mean(double[] values) {
        double sum = 0.0;
        for (double v : values) {
            sum += v;
        }
        return sum / values.length;
    }

    private static double median(double[] values) {
        double[] copy = new double[values.length];
        System.arraycopy(values, 0, copy, 0, values.length);
        insertionSort(copy);
        int mid = copy.length / 2;
        if (copy.length % 2 == 0) {
            return (copy[mid - 1] + copy[mid]) / 2.0;
        }
        return copy[mid];
    }

    private static void insertionSort(double[] arr) {
        for (int i = 1; i < arr.length; i++) {
            double key = arr[i];
            int j = i - 1;
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = key;
        }
    }

    private static final class FixedArrayList<E> extends AbstractList<E> implements RandomAccess {
        private final E[] elements;

        FixedArrayList(E[] elements) {
            this.elements = elements;
        }

        @Override
        public E get(int index) {
            return elements[index];
        }

        @Override
        public int size() {
            return elements.length;
        }
    }
}
