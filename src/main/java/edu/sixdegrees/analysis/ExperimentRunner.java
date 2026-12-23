package edu.sixdegrees.analysis;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.search.PathFinder;
import java.util.AbstractList;
import java.util.List;
import java.util.Locale;
import java.util.RandomAccess;

public final class ExperimentRunner {
    public ExperimentRunner() {}

    public List<SearchMetrics> run(
            ActorGraph graph,
            List<PathFinder> algorithms,
            List<ActorQueryPair> pairs,
            int repetitions) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph mustnt be NULL");
        }
        if (algorithms == null || algorithms.isEmpty()) {
            throw new IllegalArgumentException("Algorithms shouldn't be NULL or EMPTY");
        }
        if (pairs == null || pairs.isEmpty()) {
            throw new IllegalArgumentException("Pairs shouldn't be NULL or EMPTY");
        }
        if (repetitions < 1) {
            throw new IllegalArgumentException("Repetitions must be at least 1");
        }

        int totalRows = algorithms.size() * pairs.size() * repetitions;
        SearchMetrics[] buffer = new SearchMetrics[totalRows];
        int outIdx = 0;

        for (int a = 0; a < algorithms.size(); a++) {
            PathFinder algorithm = algorithms.get(a);
            if (algorithm == null) {
                throw new IllegalArgumentException("Algorithm shouldn't be NULL");
            }
            String algorithmName = algorithm.getClass().getSimpleName();

            for (int p = 0; p < pairs.size(); p++) {
                ActorQueryPair pair = pairs.get(p);
                if (pair == null) {
                    throw new IllegalArgumentException("Pair shouldn't  be NULL");
                }
                int sourceId = pair.sourceActorId();
                int targetId = pair.targetActorId();

               
                algorithm.findPath(graph, sourceId, targetId);

                for (int rep = 0; rep < repetitions; rep++) {
                    long startNs = System.nanoTime();
                    var result = algorithm.findPath(graph, sourceId, targetId);
                    long elapsedNs = System.nanoTime() - startNs;

                    int expandedNodes = result != null ? result.expandedNodes() : 0;
                    int chainLength = (result != null && result.found()) ? result.linkCount() : -1;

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
            throw new IllegalArgumentException("Samples shouldn't be NULL or EMPTY");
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
                throw new IllegalArgumentException("Sample shouldn't be NULL");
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
                chainSummary = String.format(Locale.ROOT,
                    "chainLength(found): mean=%.2f, median=%.2f",
                    mean(chainCopy),
                    median(chainCopy)
            );
        }

            return String.format(Locale.ROOT,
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
