package edu.sixdegrees.analysis;

import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.search.PathFinder;
import java.util.List;

/** Runs repeatable search measurements and aggregates per-algorithm observations.
 * Responsible: Fatıma. */
public final class ExperimentRunner {
    /** Creates an experiment runner.
 * Responsible: Fatıma. */ public ExperimentRunner(){}
    /** Runs each strategy for each source/target pair, collecting runtime, expanded nodes, and chain length.
 * @param graph loaded graph;
 * @param algorithms strategies to compare;
 * @param pairs ordered actor-ID pairs;
 * @param repetitions number of timed repetitions after one warm-up run.
 * @return immutable metric rows;
 * @throws IllegalArgumentException for empty inputs or repetitions below one.
 * Responsible: Fatıma. */ public List<SearchMetrics> run(ActorGraph graph,List<PathFinder> algorithms,List<int[]> pairs,int repetitions){throw new UnsupportedOperationException("TODO: implement controlled experiment runs");}
    /** Summarizes samples for one algorithm without hiding failed searches.
 * @param samples measurements belonging to the same algorithm.
 * @return formatted or structured mean/median comparison summary.
 * @throws IllegalArgumentException when samples is empty.
 * Responsible: Fatıma. */ public String summarize(List<SearchMetrics> samples){throw new UnsupportedOperationException("TODO: calculate experiment summary");}
}
