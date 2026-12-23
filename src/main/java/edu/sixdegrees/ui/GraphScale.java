package edu.sixdegrees.ui;

import edu.sixdegrees.graph.ActorGraph;
import java.util.function.Supplier;

//  A graph size for the experiments. The graph is only created when we call get()
public record GraphScale(String label, Supplier<ActorGraph> graph) {
}
