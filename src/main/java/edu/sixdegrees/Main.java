package edu.sixdegrees;

import edu.sixdegrees.analysis.*;
import edu.sixdegrees.data.*;
import edu.sixdegrees.graph.*;
import edu.sixdegrees.search.*;
import edu.sixdegrees.ui.ConsoleApplication;
import java.nio.file.Path;
import java.util.List;

/** Composition root: load TSV, build graph, create strategies and start the console app.
 * Responsible: Yiğit. */
public final class Main {
    /** Prevents instances of the entry-point utility class.
 * Responsible: Yiğit. */ private Main(){}
    /** Starts the application.
 * @param args optional single path to credits_clean.tsv.
 * @throws Exception when dataset loading or startup fails.
 * Responsible: Yiğit. */ public static void main(String[] args) throws Exception {
        Path path = ConsoleApplication.datasetPath(args);
        var source = new TsvCreditDataSource();
        var graph = new AdjacencyListActorGraph();
        graph.build(source.load(path));
        List<PathFinder> strategies = List.of(new DepthFirstSearch(),new BreadthFirstSearch(),new BidirectionalBreadthFirstSearch());
        var app = new ConsoleApplication(graph,strategies,new ExperimentRunner(),new TopActorsAnalyzer(),System.in,System.out);
        app.run();
    }
}
