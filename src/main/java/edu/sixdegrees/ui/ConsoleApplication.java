package edu.sixdegrees.ui;

import edu.sixdegrees.analysis.ActorQueryPair;
import edu.sixdegrees.analysis.AverageDistance;
import edu.sixdegrees.analysis.ExperimentRunner;
import edu.sixdegrees.analysis.SearchMetrics;
import edu.sixdegrees.analysis.TopActorsAnalyzer;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.Actor;
import edu.sixdegrees.model.ChainResult;
import edu.sixdegrees.search.PathFinder;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ConsoleApplication {
    private static final int CENTER_SAMPLE = 100; //  How many actors we try to find the most central ones
    
    private static final int REPETITIONS = 5; //  How many times we run each search in the experiments

    private ActorGraph graph;
    private List<PathFinder> algorithms;
    private ExperimentRunner experimentRunner;
    private TopActorsAnalyzer topActorsAnalyzer;
    private List<GraphScale> scales;
    private List<ActorQueryPair> pairs;
    private ActorNameIndex names;
    private BufferedReader input;
    private PrintStream output;
    private Path resultsFile; //  Results of the experiments are saved here
    private boolean inputEnded = false; //  Becomes true if there is nothing left to read

    public ConsoleApplication(ActorGraph graph, List<PathFinder> algorithms, ExperimentRunner experimentRunner,
                              TopActorsAnalyzer topActorsAnalyzer, InputStream input, PrintStream output) {
        this(graph, algorithms, experimentRunner, topActorsAnalyzer, Arrays.asList(), Arrays.asList(), input, output);
    }

    public ConsoleApplication(ActorGraph graph, List<PathFinder> algorithms, ExperimentRunner experimentRunner,
                              TopActorsAnalyzer topActorsAnalyzer, List<GraphScale> scales,
                              List<ActorQueryPair> pairs, InputStream input, PrintStream output) {
        if (graph == null || algorithms == null || experimentRunner == null || topActorsAnalyzer == null
                || scales == null || pairs == null || input == null || output == null) {
            throw new IllegalArgumentException("Parameters can't be null");
        }
        this.graph = graph;
        this.algorithms = algorithms;
        this.experimentRunner = experimentRunner;
        this.topActorsAnalyzer = topActorsAnalyzer;
        this.scales = scales;
        this.pairs = pairs;
        this.output = output;
        names = new ActorNameIndex(graph.actors()); //  Hash table to find actors by name

        //  Use the encoding of the console, otherwise some letters are read wrong on Windows
        Charset charset = StandardCharsets.UTF_8;
        if (input == System.in && System.console() != null) {
            charset = System.console().charset();
        }
        this.input = new BufferedReader(new InputStreamReader(input, charset));
    }
    //  Sets the file for the results of the experiments
    public void saveResultsTo(Path file) {
        resultsFile = file;
    }
    //  Shows the menu until the user exits
    public int run() {
        int topActorsOption = algorithms.size() + 1;
        int experimentsOption = algorithms.size() + 2;

        while (!inputEnded) {
            output.println();
            output.println("=== Six Degrees Explorer ===");
            for (int i = 0; i < algorithms.size(); i++) {
                output.println((i + 1) + ". Find a chain with " + getName(algorithms.get(i)));
            }
            output.println(topActorsOption + ". Top actors around a center");
            output.println(experimentsOption + ". Run experiments");
            output.println("0. Exit");

            String line = ask("Choice: ");
            if (line == null) {
                break;
            }
            int choice = toNumber(line);
            if (choice == 0) {
                break;
            } else if (choice >= 1 && choice <= algorithms.size()) {
                findChain(algorithms.get(choice - 1));
            } else if (choice == topActorsOption) {
                showTopActors();
            } else if (choice == experimentsOption) {
                runExperiments();
            } else {
                output.println("Invalid choice. Enter a number from 0 to " + experimentsOption + ".");
            }
        }

        if (inputEnded) {
            output.println();
        }
        output.println("Goodbye.");
        return 0;
    }

    //  Gets the dataset path from the arguments, or returns the default path
    public static Path datasetPath(String[] args) {
        if (args == null || args.length == 0) {
            return Path.of("data", "credits_clean.tsv");
        }
        if (args.length > 1 || args[0].isBlank()) {
            throw new IllegalArgumentException("Expected only one argument: the path of credits_clean.tsv");
        }
        return Path.of(args[0]);
    }

    //  Asks for two actors, runs the algorithm and prints the result
    private void findChain(PathFinder algorithm) {
        Actor source = askActor("From: ");
        if (source == null) {
            return;
        }
        Actor target = askActor("To: ");
        if (target == null) {
            return;
        }

        ChainResult result = algorithm.findPath(graph, source.id(), target.id());
        output.println();
        if (result.found()) {
            String word = result.linkCount() == 1 ? "link" : "links";
            output.println("Chain found with " + getName(algorithm) + " (" + result.linkCount() + " " + word + ")");
            printChain(result);
        } else {
            output.println("No chain exists between " + source.name() + " and " + target.name() + ".");
        }
        double seconds = result.elapsedNanos() / 1000000000.0;
        output.printf(Locale.ROOT, "Explored actors: %,d   Execution time: %.6f seconds%n", result.expandedNodes(), seconds);
    }

    //  Prints the chain, O(n), n = number of links
    private void printChain(ChainResult result) {
        int links = result.linkCount();
        output.println("  " + graph.actor(result.actorIds().get(0)).name());
        for (int i = 0; i < links; i++) {
            if (links > 20 && i == 10) { //  DFS chains can be very long, so only print the first 10 and last 10
                output.println("  ... " + (links - 20) + " more links ...");
                i = links - 10;
            }
            String movie = result.movieTitles().get(i);
            String actor = graph.actor(result.actorIds().get(i + 1)).name();
            output.println("    -> [" + movie + "] -> " + actor);
        }
    }

    //  Prints the closest actors to the center and the average distance
    private void showTopActors() {
        String name = ask("Center actor [Kevin Bacon]: ");
        if (name == null) {
            return;
        }
        if (name.isEmpty()) {
            name = "Kevin Bacon";
        }
        Actor[] found = names.find(name);
        if (found.length == 0) {
            output.println("No actor named \"" + name + "\" in the dataset.");
            return;
        }
        Actor center = chooseActor(found);
        if (center == null) {
            return;
        }

        List<TopActorsAnalyzer.ActorDistance> top = topActorsAnalyzer.topTen(graph, center.id());
        output.println();
        output.println("Closest actors to " + center.name() + ":");
        for (int i = 0; i < top.size(); i++) {
            output.println("  #" + (i + 1) + " " + top.get(i).actor().name() + " (distance " + top.get(i).distance() + ")");
        }
        AverageDistance average = topActorsAnalyzer.averageDistance(graph, center.id());
        output.printf(Locale.ROOT, "Average distance to %,d reachable actors: %.4f (%,d unreachable)%n",
                average.reachableActorCount(), average.meanDistance(), average.unreachableActorCount());
        
        output.println();
        output.println("Number of actors at each distance from " + center.name() + ":");
        int[] counts = topActorsAnalyzer.distanceCounts(graph, center.id());
        for (int i = 1; i < counts.length; i++) {
            output.printf(Locale.ROOT, "  %d: %,d actors%n", i, counts[i]);
        }

        output.println();
        output.println("Most central actors (among the " + CENTER_SAMPLE + " actors with the most co-stars):");
        List<TopActorsAnalyzer.CentralActor> central = topActorsAnalyzer.mostCentral(graph, CENTER_SAMPLE);
        for (int i = 0; i < central.size(); i++) {
            output.printf(Locale.ROOT, "  #%d %s (average distance %.4f)%n",
                    i + 1, central.get(i).actor().name(), central.get(i).averageDistance());
        }
    }

    //  Runs all algorithms with the same pairs on each graph size
    private void runExperiments() {
        if (scales.isEmpty() || pairs.isEmpty()) {
            output.println("No experiment pairs found. Put experiment_pairs.tsv next to the dataset and restart.");
            return;
        }
        output.println("Running experiments, this can take a few minutes.");
         String csv = "scale,actors,algorithm,source_id,target_id,chain_length,expanded,ms\n";
        for (GraphScale scale : scales) {
            output.println();
            output.println("Preparing " + scale.label() + "...");
            ActorGraph scaleGraph = scale.graph().get();
            output.printf(Locale.ROOT, "%,d actors, %,d links%n", scaleGraph.vertexCount(), scaleGraph.edgeCount());

            //  Skip the pairs if one of the actors is not in this graph
            ActorQueryPair[] usable = new ActorQueryPair[pairs.size()];
            int count = 0;
            for (ActorQueryPair pair : pairs) {
                if (scaleGraph.actor(pair.sourceActorId()) != null && scaleGraph.actor(pair.targetActorId()) != null) {
                    usable[count] = pair;
                    count++;
                }
            }
            output.println(count + " pairs measured, " + (pairs.size() - count) + " skipped, " + REPETITIONS + " runs each");
            if (count == 0) {
                continue;
            }

            List<ActorQueryPair> usablePairs = Arrays.asList(Arrays.copyOf(usable, count));
            List<SearchMetrics> results = experimentRunner.run(scaleGraph, algorithms, usablePairs, REPETITIONS);

            //  The results are in order of algorithms, so print them part by part
            int size = count * REPETITIONS;
            for (int i = 0; i < algorithms.size(); i++) {
                output.println(experimentRunner.summarize(results.subList(i * size, (i + 1) * size)));
            }
                csv += toCsv(scale.label(), scaleGraph.vertexCount(), usablePairs, results);
        }
                saveResults(csv);
    }
        //  Creates one line for each algorithm and pair, the time is the average of the repetitions
    private String toCsv(String scale, int actors, List<ActorQueryPair> pairs, List<SearchMetrics> results) {
        String text = "";
        for (int i = 0; i < results.size(); i += REPETITIONS) {
            double total = 0;
            for (int j = 0; j < REPETITIONS; j++) {
                total += results.get(i + j).elapsedNanos() / 1000000.0;
            }
            SearchMetrics first = results.get(i);
            ActorQueryPair pair = pairs.get(i / REPETITIONS % pairs.size());
            text += String.format(Locale.ROOT, "%s,%d,%s,%d,%d,%d,%d,%.4f%n", scale, actors, first.algorithm(),
                    pair.sourceActorId(), pair.targetActorId(), first.chainLength(), first.expandedNodes(),
                    total / REPETITIONS);
        }
        return text;
    }

    //  Writes the results to the file
    private void saveResults(String csv) {
        if (resultsFile == null) {
            return;
        }
        try (PrintWriter writer = new PrintWriter(resultsFile.toFile(), StandardCharsets.UTF_8)) {
            writer.print(csv);
            output.println();
            output.println("Results saved to " + resultsFile);
        } catch (IOException e) {
            output.println("Could not save the results: " + e.getMessage());
        }
    }
    //  Asks for a name until it finds the actor, returns null if the user cancels
    private Actor askActor(String question) {
        while (true) {
            String name = ask(question);
            if (name == null) {
                return null;
            }
            if (name.isEmpty()) {
                output.println("Cancelled.");
                return null;
            }
            Actor[] found = names.find(name);
            if (found.length > 0) {
                return chooseActor(found);
            }
            output.println("No actor named \"" + name + "\" in the dataset. Try again or press Enter to cancel.");
        }
    }

    //  If there are actors with the same name, asks which one
    private Actor chooseActor(Actor[] found) {
        if (found.length == 1) {
            return found[0];
        }
        output.println("There are " + found.length + " actors with this name:");
        for (int i = 0; i < found.length; i++) {
            int coStars = graph.neighbors(found[i].id()).size();
            output.print("  " + (i + 1) + ". " + found[i].name() + " (ID " + found[i].id() + ", " + coStars + " co-stars");
            if (coStars > 0) {
                output.print(", played in " + graph.neighbors(found[i].id()).get(0).movieTitle());
            }
            output.println(")");
        }
        while (true) {
            String line = ask("Which one? ");
            if (line == null) {
                return null;
            }
            int choice = toNumber(line);
            if (choice >= 1 && choice <= found.length) {
                return found[choice - 1];
            }
            output.println("Enter a number from 1 to " + found.length + ".");
        }
    }

    //  Prints the question and reads the answer, returns null if the input ended
    private String ask(String question) {
        output.print(question);
        output.flush();
        try {
            String line = input.readLine();
            if (line != null) {
                return line.trim();
            }
        } catch (IOException e) {
            output.println("Could not read the input: " + e.getMessage());
        }
        inputEnded = true;
        return null;
    }

    private int toNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1; //  Not a number
        }
    }

    //  Adds spaces to the class name, "DepthFirstSearch" becomes "Depth First Search"
    private String getName(PathFinder algorithm) {
        String className = algorithm.getClass().getSimpleName();
        String name = "";
        for (int i = 0; i < className.length(); i++) {
            char c = className.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                name += " ";
            }
            name += c;
        }
        return name;
    }
}
