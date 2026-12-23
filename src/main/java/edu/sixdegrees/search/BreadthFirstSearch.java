package edu.sixdegrees.search;

import edu.sixdegrees.collections.CustomHashTable;
import edu.sixdegrees.collections.CustomQueue;
import edu.sixdegrees.collections.IntObjectTable;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ActorPair;
import edu.sixdegrees.model.ChainResult;
import edu.sixdegrees.collections.CustomArrayList;
import java.util.List;

public final class BreadthFirstSearch implements PathFinder {

	//  Finds the shortest chain with BFS. O(V + E)
	@Override
	public ChainResult findPath(ActorGraph graph, int sourceActorId, int targetActorId) {
		SearchSupport.validateInputs(graph, sourceActorId, targetActorId);
		long startNanos = System.nanoTime();
		
		if (sourceActorId==targetActorId) {
			List<Integer> singleActor = new CustomArrayList<>();
			singleActor.add(sourceActorId);
			List<String> emptyMovies = new CustomArrayList<>();
			long elapsedNanos = System.nanoTime() - startNanos;
			
			return new ChainResult(singleActor, emptyMovies, 0, elapsedNanos);
		}
		
		CustomQueue<Integer> queue = new CustomQueue<>(16);
		IntObjectTable<SearchSupport.Step> visited = new CustomHashTable<>(16);
		int expandedNodes = 0;
		
		visited.put(sourceActorId, new SearchSupport.Step(-1, null));
		queue.add(sourceActorId);
		
		while (!queue.isEmpty()) {
			int current =queue.remove();
			expandedNodes++;
			
			List<ActorPair> neighbors = graph.neighbors(current);
			for (int i = 0; i < neighbors.size(); i++) {
				ActorPair edge = neighbors.get(i);
				int nextId = SearchSupport.neighborId(edge, current);
				
				if (visited.get(nextId) != null) {
					continue;
				}
				
				visited.put(nextId, new SearchSupport.Step(current, edge.movieTitle()));
				
				//  BFS goes level by level, so the first chain we find is the shortest
				if (nextId == targetActorId) {
					List<Integer> actors = new CustomArrayList<>();
					List<String> movies = new CustomArrayList<>();
					SearchSupport.reconstructPath(visited, targetActorId, actors, movies);
					long elapsedNanos = System.nanoTime() - startNanos;
					
					return new ChainResult(actors, movies, expandedNodes, elapsedNanos);
				}
				
				queue.add(nextId);
			}
		}
		
		List<Integer> emptyActors = new CustomArrayList<>();
		List<String> emptyMovies = new CustomArrayList<>();
		long elapsedNanos = System.nanoTime() - startNanos;
		
		return new ChainResult(emptyActors, emptyMovies, expandedNodes, elapsedNanos);
	}

}
