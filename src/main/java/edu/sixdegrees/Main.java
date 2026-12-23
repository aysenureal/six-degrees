package edu.sixdegrees;

import edu.sixdegrees.analysis.ActorQueryPair;
import edu.sixdegrees.analysis.ExperimentRunner;
import edu.sixdegrees.analysis.TopActorsAnalyzer;
import edu.sixdegrees.data.TsvCreditDataSource;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.graph.AdjacencyListActorGraph;
import edu.sixdegrees.model.Credit;
import edu.sixdegrees.search.BidirectionalBreadthFirstSearch;
import edu.sixdegrees.search.BreadthFirstSearch;
import edu.sixdegrees.search.DepthFirstSearch;
import edu.sixdegrees.search.PathFinder;
import edu.sixdegrees.ui.ConsoleApplication;
import edu.sixdegrees.ui.ExperimentPairFile;
import edu.sixdegrees.ui.GraphScale;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;



public class Main {


        public static void main(String[] args) {
            try {
                //  Get the dataset path, uses the default one if there are no arguments
                Path path = ConsoleApplication.datasetPath(args);
                    if (!Files.isRegularFile(path)) {
                        throw new IOException("File not found: " + path.toAbsolutePath());
                    }

                System.out.println("Loading " + path + "....");
                //  Reads the file and creates the graph with all movies
                List<Credit> credits = new TsvCreditDataSource().load(path);
                ActorGraph graph = createGraph(credits, 0);
                    if (graph.vertexCount() == 0) {
                        throw new IllegalArgumentException("The graph has no actors");
                    }
                    System.out.printf(Locale.ROOT, "Loaded %,d actors and %,d links.%n", graph.vertexCount(), graph.edgeCount());

            //  The algorithms are shown in the menu in this order
            List<PathFinder> algorithms = Arrays.asList(
                    new DepthFirstSearch(),
                    new BreadthFirstSearch(),
                    new BidirectionalBreadthFirstSearch());

            //  Graph sizes for the experiments, the smaller ones are created only when we run the experiments
            List<GraphScale> scales = Arrays.asList(
                    new GraphScale("movies after 2010", () -> createGraph(credits, 2010)),
                    new GraphScale("movies after 2000", () -> createGraph(credits, 2000)),
                    new GraphScale("all movies", () -> graph));

            List<ActorQueryPair> pairs = ExperimentPairFile.load(path.resolveSibling("experiment_pairs.tsv"));

            ConsoleApplication app = new ConsoleApplication(graph, algorithms, new ExperimentRunner(),
                    new TopActorsAnalyzer(), scales, pairs, System.in, System.out);
            app.saveResultsTo(Path.of("results.csv"));
            System.exit(app.run());
            } 
            
            catch (IOException | IllegalArgumentException e) { //  If something goes wrong at the start, print the reason and exit
            System.err.println("Cannot start: " + e.getMessage());
            System.err.println("Usage: java -cp out edu.sixdegrees.Main [path of credits_clean.tsv]");
            System.exit(1);
        }
    }

            //  Creates a graph with the movies released after the given year
            private static ActorGraph createGraph(List<Credit> credits, int year) {
                AdjacencyListActorGraph graph = new AdjacencyListActorGraph();
                graph.build(credits, year);
                
                return graph;
    }
}
