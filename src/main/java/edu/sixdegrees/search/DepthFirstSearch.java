package edu.sixdegrees.search;

import edu.sixdegrees.collections.CustomHashTable;
import edu.sixdegrees.collections.CustomStack;
import edu.sixdegrees.collections.IntObjectTable;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ActorPair;
import edu.sixdegrees.model.ChainResult;
import edu.sixdegrees.collections.CustomArrayList;
import java.util.List;

public final class DepthFirstSearch implements PathFinder {

	//  Finds a chain with DFS, but it may not be the shortest one. O(V + E)
	@Override
	public ChainResult findPath(ActorGraph graph, int sourceActorId, int targetActorId) {
		SearchSupport.validateInputs(graph, sourceActorId, targetActorId);
		long startNanos = System.nanoTime();
		
		if (sourceActorId == targetActorId) {
			List<Integer> singleActor = new CustomArrayList<>();
			singleActor.add(sourceActorId);
			List<String> emptyMovies = new CustomArrayList<>();
			long elapsedNanos = System.nanoTime() - startNanos;
			
			return new ChainResult(singleActor, emptyMovies, 0, elapsedNanos);
		}
		
		CustomStack<Integer> stack = new CustomStack<>(16);
		IntObjectTable<SearchSupport.Step> visited = new CustomHashTable<>(16);
		IntObjectTable<Boolean> closed = new CustomHashTable<>(16);
		int expandedNodes = 0;
		
		visited.put(sourceActorId, new SearchSupport.Step(-1, null));
		stack.add(sourceActorId);
		
		while (!stack.isEmpty()) {
			int current = stack.remove();
			//  An actor can be added more than once, skip it if we already visited it
			if (closed.containsKey(current)) continue;
			closed.put(current, true);
			expandedNodes++;
			
			if (current == targetActorId) {
				List<Integer> actors = new CustomArrayList<>();
				List<String> movies = new CustomArrayList<>();
				SearchSupport.reconstructPath(visited, targetActorId, actors, movies);
				long elapsedNanos = System.nanoTime() - startNanos;
				
				return new ChainResult(actors, movies, expandedNodes, elapsedNanos);
			}
			
			List<ActorPair> neighbors = graph.neighbors(current);
			for (int i = neighbors.size() - 1; i>= 0; i--) {
				ActorPair edge = neighbors.get(i);
				int nextId = SearchSupport.neighborId(edge, current);
				
				if (!closed.containsKey(nextId)) {
					visited.put(nextId, new SearchSupport.Step(current, edge.movieTitle()));
					stack.add(nextId);
				}
			}
		}
		
		List<Integer> emptyActors = new CustomArrayList<>();
		List<String> emptyMovies = new CustomArrayList<>();
		long elapsedNanos = System.nanoTime() - startNanos;
		
		return new ChainResult(emptyActors, emptyMovies, expandedNodes, elapsedNanos);
	}
	

}
