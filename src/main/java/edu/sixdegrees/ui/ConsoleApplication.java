package edu.sixdegrees.ui;

import edu.sixdegrees.analysis.ExperimentRunner;
import edu.sixdegrees.analysis.TopActorsAnalyzer;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.search.PathFinder;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;

/** Console interaction layer for selecting algorithms, querying chains, and viewing reports. Contains no graph/search business logic.
 * Responsible: Yiğit. */
public final class ConsoleApplication {
    /** Wires collaborators and I/O streams.
 * @param graph loaded graph;
 * @param algorithms available strategies;
 * @param experimentRunner metrics service;
 * @param topActorsAnalyzer ranking service;
 * @param input user input;
 * @param output user-facing output.
 * @throws IllegalArgumentException if dependencies are null.
 * Responsible: Yiğit. */ public ConsoleApplication(ActorGraph graph,List<PathFinder> algorithms,ExperimentRunner experimentRunner,TopActorsAnalyzer topActorsAnalyzer,InputStream input,PrintStream output){throw new UnsupportedOperationException("TODO: wire UI dependencies");}
    /** Runs the menu until the user chooses exit or input ends.
 * @return process status code, zero for normal exit.
 * Responsible: Yiğit. */ public int run(){throw new UnsupportedOperationException("TODO: implement menu loop");}
    /** Parses the configured dataset path from the command line.
 * @param args program arguments.
 * @return data path, using documented default when omitted.
 * @throws IllegalArgumentException for unsupported argument shapes.
 * Responsible: Yiğit. */ public static Path datasetPath(String[] args){throw new UnsupportedOperationException("TODO: parse optional dataset path");}
}
