package edu.sixdegrees.search;

import edu.sixdegrees.collections.IntObjectTable;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ActorPair;
import java.util.Collections;
import java.util.List;



public final class SearchSupport {
	
	static class Step {
		final int parentActorId;
		final String movieTitle;
	
	Step(int parentActorId, String movieTitle) {
		this.parentActorId = parentActorId;
		this.movieTitle = movieTitle;
		
	}

	}
	
	private SearchSupport() {
		
	}
	
	static void validateInputs(ActorGraph graph, int sourceActorId, int targetActorId) {
		if (graph==null) {
			throw new IllegalArgumentException("Graph must not be null");
		}
		if (graph.actor(sourceActorId)==null) {
			throw new IllegalArgumentException("Unknown source Actor ID: " + sourceActorId);
		}
		if (graph.actor(targetActorId)==null) {
			throw new IllegalArgumentException("Unknown target Actor ID: " + targetActorId);
	}
}
	static int neighborId(ActorPair edge, int currentActorId) {
		if (edge.firstActorId()==currentActorId) {
			return edge.secondActorId();
		}
		else {
			return edge.firstActorId();
		}
	}
	
	static void reconstructPath(
			IntObjectTable<Step> visited,
			int targetActorId,
			List<Integer> actorPathOut,
			List<String> moviePathOut) {
		
		int current = targetActorId;
		while (current != -1) {
			actorPathOut.add(current);
			Step step = visited.get(current);
			if (step.parentActorId != -1) {
				moviePathOut.add(step.movieTitle);
			}
			current = step.parentActorId;
		}
		Collections.reverse(actorPathOut);
		Collections.reverse(moviePathOut);
	}
	
}
