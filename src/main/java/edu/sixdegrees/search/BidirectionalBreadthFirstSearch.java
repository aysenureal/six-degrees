package edu.sixdegrees.search;

import edu.sixdegrees.collections.CustomHashTable;
import edu.sixdegrees.collections.CustomQueue;
import edu.sixdegrees.collections.IntObjectTable;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.ActorPair;
import edu.sixdegrees.model.ChainResult;
import edu.sixdegrees.collections.CustomArrayList;
import java.util.Collections;
import java.util.List;

public final class BidirectionalBreadthFirstSearch implements PathFinder {
	
	private static class NodeState {
		final int parentActorId;
		final String movieTitle;
		final int distance;
		
		NodeState(int parentActorId, String movieTitle, int distance) {
			this.parentActorId = parentActorId;
			this.movieTitle = movieTitle;
			this.distance = distance;
		}
	}
	
	//  Finds the shortest chain with two BFS searches, one from each actor. They meet in the middle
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
		
		CustomQueue<Integer> forwardQueue = new CustomQueue<>(16);
		CustomQueue<Integer> backwardQueue = new CustomQueue<>(16);
		IntObjectTable<NodeState> forwardVisited = new CustomHashTable<>(16);
		IntObjectTable<NodeState> backwardVisited = new CustomHashTable<>(16);
		
		forwardVisited.put(sourceActorId, new NodeState(-1, null, 0));
		forwardQueue.add(sourceActorId);
		
		backwardVisited.put(targetActorId, new NodeState(-1, null, 0));
		backwardQueue.add(targetActorId);
		
		int expandedNodes=0;
		int bestDistance = Integer.MAX_VALUE;
		int bestMeetingActor = -1;
		
		while(!forwardQueue.isEmpty() && !backwardQueue.isEmpty()) {
			CustomQueue<Integer> activeQueue;
			IntObjectTable<NodeState> activeVisited;
			IntObjectTable<NodeState> otherVisited;
			
			if (forwardQueue.size() <= backwardQueue.size()) {
				activeQueue = forwardQueue;
				activeVisited = forwardVisited;
				otherVisited = backwardVisited;
			} else {
				activeQueue = backwardQueue;
				activeVisited = backwardVisited;
				otherVisited = forwardVisited;
			}
			
			//  Finish the whole level, the first meeting actor may not give the shortest chain
			int layerSize = activeQueue.size();
			for (int i = 0; i < layerSize; i++) {
				int current = activeQueue.remove();
				expandedNodes++;
				
				NodeState currentState = activeVisited.get(current);
				int nextDist = currentState.distance + 1;
				
				List<ActorPair> neighbors = graph.neighbors(current);
				for (int j = 0; j < neighbors.size(); j++) {
					ActorPair edge = neighbors.get(j);
					int nextId = SearchSupport.neighborId(edge, current);
					
					if (activeVisited.get(nextId) == null) {
						activeVisited.put(nextId, new NodeState(current, edge.movieTitle(), nextDist));
						activeQueue.add(nextId);
					}
					
					NodeState otherState = otherVisited.get(nextId);
					if (otherState != null) {
						NodeState activeState = activeVisited.get(nextId);
						int totalDist = activeState.distance + otherState.distance;
						
						if (totalDist < bestDistance) {
							bestDistance = totalDist;
							bestMeetingActor = nextId;
						}
						else if (totalDist == bestDistance && nextId < bestMeetingActor) {
							bestMeetingActor = nextId;
						}
					}
				}
			}
			
			//  The two searches met, so we can stop
			if (bestMeetingActor != -1) {
				break;
			}
			
		}
		
		if (bestMeetingActor == -1) {
			List<Integer> emptyActors = new CustomArrayList<>();
			List<String> emptyMovies = new CustomArrayList<>();
			long elapsedNanos = System.nanoTime() - startNanos;
			
			return new ChainResult(emptyActors, emptyMovies, expandedNodes, elapsedNanos);
		}
		
		List<Integer> actors = new CustomArrayList<>();
		List<String> movies = new CustomArrayList<>();
		reconstructBidirectionalPath(forwardVisited, backwardVisited, bestMeetingActor, actors, movies);
		long elapsedNanos = System.nanoTime() - startNanos;
		
		return new ChainResult(actors, movies, expandedNodes, elapsedNanos);
		
	}
		
		private static void reconstructBidirectionalPath(
				IntObjectTable<NodeState> forwardVisited,
				IntObjectTable<NodeState> backwardVisited,
				int meetingActorId,
				List<Integer> actorsOut,
				List<String> moviesOut) {
			
			int current = meetingActorId;
			while (current != -1) {
				actorsOut.add(current);
				NodeState state = forwardVisited.get(current);
				if (state.parentActorId != -1) {
					moviesOut.add(state.movieTitle);
				}
				
				current = state.parentActorId;
			}
			
			Collections.reverse(actorsOut);
			Collections.reverse(moviesOut);
			
			current = meetingActorId;
			NodeState backState = backwardVisited.get(current);
			while (backState != null && backState.parentActorId != -1) {
				moviesOut.add(backState.movieTitle);
				int nextActor = backState.parentActorId;
				actorsOut.add(nextActor);
				current = nextActor;
				backState = backwardVisited.get(current);
			}
			
		}
	}
	
	

