package edu.sixdegrees.graph;

import edu.sixdegrees.model.ActorPair;
import edu.sixdegrees.model.Credit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdjacencyListActorGraphTest {

    @Test
    void createsUndirectedPairsAndIgnoresDuplicateCreditRows() {
        AdjacencyListActorGraph graph = new AdjacencyListActorGraph();
        graph.build(List.of(
                credit(10, "Film", 2005, 1, "Alice", 1),
                credit(10, "Film", 2005, 2, "Bob", 2),
                credit(10, "Film", 2005, 2, "Bob", 2),
                credit(10, "Film", 2005, 3, "Cara", 3)));

        assertEquals(3, graph.vertexCount());
        assertEquals(3, graph.edgeCount());
        assertEquals(2, graph.neighbors(1).size());
        assertEquals(2, graph.neighbors(2).size());
        assertTrue(hasNeighbor(graph.neighbors(1), 1, 2));
        assertTrue(hasNeighbor(graph.neighbors(2), 2, 1));
        assertFalse(hasNeighbor(graph.neighbors(1), 1, 1));
        assertThrows(UnsupportedOperationException.class,
                () -> graph.neighbors(1).clear());
    }
    @Test
    void keepsOneNeighborAndChoosesLowestSharedMovieId() {
        AdjacencyListActorGraph graph = new AdjacencyListActorGraph();
        graph.build(List.of(
                credit(20, "Later ID Film", 2005, 1, "Alice", 1),
                credit(20, "Later ID Film", 2005, 2, "Bob", 2),
                credit(10, "Earlier ID Film", 2004, 1, "Alice", 1),
                credit(10, "Earlier ID Film", 2004, 2, "Bob", 2)));

        assertEquals(1, graph.edgeCount());
        assertEquals(1, graph.neighbors(1).size());
        assertEquals(10, graph.neighbors(1).get(0).movieId());
        assertEquals("Earlier ID Film", graph.neighbors(1).get(0).movieTitle());
    }
    @Test
    void cutoffIsExclusiveAndSecondBuildReplacesThePreviousGraph() {
        AdjacencyListActorGraph graph = new AdjacencyListActorGraph();
        List<Credit> credits = List.of(
                credit(10, "Older Film", 2005, 1, "Alice", 1),
                credit(10, "Older Film", 2005, 2, "Bob", 2),
                credit(20, "Newer Film", 2015, 2, "Bob", 1),
                credit(20, "Newer Film", 2015, 3, "Cara", 2));

        graph.build(credits, 0);
        assertEquals(3, graph.vertexCount());
        assertEquals(2, graph.edgeCount());

        graph.build(credits, 2010);
        assertEquals(2, graph.vertexCount());
        assertEquals(1, graph.edgeCount());
        assertNull(graph.actor(1));
        assertTrue(graph.actor(2) != null);
        assertTrue(graph.actor(3) != null);
    }
    @Test
    void rejectsNullCreditsAndNegativeCutoff() {
        AdjacencyListActorGraph graph = new AdjacencyListActorGraph();

        assertThrows(IllegalArgumentException.class, () -> graph.build(null));
        assertThrows(IllegalArgumentException.class, () -> graph.build(List.of(), -1));
    }

    private static boolean hasNeighbor(List<ActorPair> pairs, int actorId, int expectedOtherId) {
        return pairs.stream().anyMatch(pair -> pair.otherActorId(actorId) == expectedOtherId);
    }

    private static Credit credit(
            int movieId, String title, int year, int actorId, String actorName, int billingOrder) {
        return new Credit(movieId, title, year, actorId, actorName, billingOrder);
    }
}
