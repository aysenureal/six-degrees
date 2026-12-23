package edu.sixdegrees.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.sixdegrees.analysis.ActorQueryPair;
import edu.sixdegrees.analysis.ExperimentRunner;
import edu.sixdegrees.analysis.TopActorsAnalyzer;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.model.Actor;
import edu.sixdegrees.model.ActorPair;
import edu.sixdegrees.search.BidirectionalBreadthFirstSearch;
import edu.sixdegrees.search.BreadthFirstSearch;
import edu.sixdegrees.search.DepthFirstSearch;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConsoleApplicationTest {
    //  The example graph from the project slides
    private static final class SlideGraph implements ActorGraph {
        private final List<Actor> actors = List.of(
                new Actor(1, "A"), new Actor(2, "B"), new Actor(3, "C"), new Actor(4, "D"),
                new Actor(5, "E"), new Actor(6, "F"), new Actor(7, "G"), new Actor(8, "H"),
                new Actor(9, "Loner"), new Actor(10, "Same Name"), new Actor(11, "Same Name"),
                new Actor(12, "Penélope Irı"));
        private final ActorPair[] links = {
            new ActorPair(1, 2, 1, "M1"), new ActorPair(1, 3, 1, "M1"), new ActorPair(1, 8, 2, "M2"),
            new ActorPair(2, 3, 1, "M1"), new ActorPair(2, 4, 3, "M3"), new ActorPair(3, 5, 4, "M4"),
            new ActorPair(4, 5, 5, "M5"), new ActorPair(5, 7, 7, "M7"), new ActorPair(6, 7, 8, "M8"),
            new ActorPair(7, 8, 6, "M6"), new ActorPair(1, 11, 9, "M9")};

        @Override
        public Actor actor(int id) {
            return id >= 1 && id <= actors.size() ? actors.get(id - 1) : null;
        }

        @Override
        public List<ActorPair> neighbors(int id) {
            ActorPair[] result = new ActorPair[links.length];
            int count = 0;
            for (int other = 1; other <= actors.size(); other++) {
                for (ActorPair link : links) {
                    if ((link.firstActorId() == id && link.secondActorId() == other)
                            || (link.secondActorId() == id && link.firstActorId() == other)) {
                        result[count] = link;
                        count++;
                    }
                }
            }
            return Arrays.asList(Arrays.copyOf(result, count));
        }

        @Override
        public List<Actor> actors() {
            return actors;
        }

        @Override
        public int vertexCount() {
            return actors.size();
        }

        @Override
        public long edgeCount() {
            return links.length;
        }
    }

    //  Runs the program with the given inputs and returns what it prints
    private static String session(String... lines) {
        ActorGraph graph = new SlideGraph();
        String text = lines.length == 0 ? "" : String.join("\n", lines) + "\n";
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ConsoleApplication app = new ConsoleApplication(graph,
                List.of(new DepthFirstSearch(), new BreadthFirstSearch(), new BidirectionalBreadthFirstSearch()),
                new ExperimentRunner(), new TopActorsAnalyzer(),
                List.of(new GraphScale("test graph", () -> graph)),
                List.of(new ActorQueryPair(1, 6), new ActorQueryPair(1, 999)),
                new ByteArrayInputStream(text.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(bytes, true, StandardCharsets.UTF_8));
        assertEquals(0, app.run());
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void bothBfsVariantsShowTheThreeLinkChainFromTheSlides() {
        for (String option : List.of("2", "3")) {
            String out = session(option, "A", "F", "0");
            assertTrue(out.contains("(3 links)\n  A\n    -> [M2] -> H\n    -> [M6] -> G\n    -> [M8] -> F\n"), out);
            assertTrue(out.contains("Explored actors: "), out);
            assertTrue(out.contains("Execution time: "), out);
        }
    }

    @Test
    void dfsShowsTheLongerFiveLinkChain() {
        assertTrue(session("1", "A", "F", "0").contains("Depth First Search (5 links)"));
    }

    @Test
    void disconnectedActorsGiveAClearMessage() {
        String out = session("2", "A", "Loner", "0");
        assertTrue(out.contains("No chain exists between A and Loner."), out);
    }

    @Test
    void sameActorIsAZeroLinkChain() {
        assertTrue(session("3", "A", "a", "0").contains("(0 links)"));
    }

    @Test
    void invalidMenuChoicesAreRejectedAndTheMenuContinues() {
        String out = session("abc", "", "-1", "6", "99999999999", "0");
        assertEquals(5, out.split("Invalid choice", -1).length - 1);
        assertTrue(out.endsWith("Goodbye.\n"), out);
    }

    @Test
    void unknownNameIsAskedAgainAndBlankCancels() {
        String out = session("2", "Nobody", "A", "", "0");
        assertTrue(out.contains("No actor named \"Nobody\""), out);
        assertTrue(out.contains("Cancelled."), out);
        assertFalse(out.contains("Chain found"), out);
    }

    @Test
    void duplicateNamesAskWhichPersonIsMeant() {
        String out = session("2", "Same Name", "5", "0", "2", "A", "0");
        assertTrue(out.contains("1. Same Name (ID 10, 0 co-stars)"), out);
        assertTrue(out.contains("2. Same Name (ID 11, 1 co-stars, played in M9)"), out);
        assertTrue(out.contains("(1 link)"), out);
    }

    @Test
    void namesIgnoreCaseAccentsAndTheTurkishLocale() {
        Locale before = Locale.getDefault();
        Locale.setDefault(new Locale("tr", "TR"));
        try {
            assertTrue(session("2", "  PENELOPE   IRI ", "loner", "0").contains("between Penélope Irı and Loner"));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void differentNamesWithTheSameHashCodeStayApart() {
        String first = "aea";
        String second = "c'a";
        assertEquals(first.hashCode(), second.hashCode());
        ActorNameIndex index = new ActorNameIndex(List.of(new Actor(1, first), new Actor(2, second)));
        assertEquals(1, index.find(first)[0].id());
        assertEquals(2, index.find(second)[0].id());
    }

    @Test
    void endOfInputExitsCleanlyAtEveryPrompt() {
        assertTrue(session().endsWith("Goodbye.\n"));
        assertTrue(session("2").endsWith("Goodbye.\n"));
        assertTrue(session("2", "A").endsWith("Goodbye.\n"));
        assertTrue(session("2", "Same Name").endsWith("Goodbye.\n"));
        assertTrue(session("4").endsWith("Goodbye.\n"));
    }

    @Test
    void topActorsListsTheClosestActors() {
        String out = session("4", "F", "0");
        assertTrue(out.contains("#1 G (distance 1)"), out);
        assertTrue(out.contains("Average distance to 8 reachable actors"), out);
    }

    @Test
    void missingDefaultCenterReturnsToTheMenu() {
        String out = session("4", "", "0");
        assertTrue(out.contains("No actor named \"Kevin Bacon\""), out);
        assertTrue(out.endsWith("Goodbye.\n"), out);
    }

    @Test
    void experimentsReportSkippedPairsAndEveryAlgorithm() {
        String out = session("5", "0");
        assertTrue(out.contains("1 pairs measured, 1 skipped"), out);
        for (String name : List.of("DepthFirstSearch |", "BreadthFirstSearch |", "BidirectionalBreadthFirstSearch |")) {
            assertTrue(out.contains("\n" + name), out);
        }
    }

    @Test
    void datasetPathHandlesDefaultCustomAndInvalidArguments() {
        assertEquals(Path.of("data", "credits_clean.tsv"), ConsoleApplication.datasetPath(new String[0]));
        assertEquals(Path.of("x.tsv"), ConsoleApplication.datasetPath(new String[] {"x.tsv"}));
        assertThrows(IllegalArgumentException.class, () -> ConsoleApplication.datasetPath(new String[] {"a", "b"}));
        assertThrows(IllegalArgumentException.class, () -> ConsoleApplication.datasetPath(new String[] {" "}));
    }

    @Test
    void nullDependenciesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new ConsoleApplication(null, null, null, null, null, null));
    }

    @Test
    void pairFileIsParsedAndBadRowsNameTheirLine(@TempDir Path folder) throws IOException {
        Path file = folder.resolve("pairs.tsv");
        assertTrue(ExperimentPairFile.load(file).isEmpty());
        Files.writeString(file, "source_id\ttarget_id\tcategory\n1\t2\tclose\n\n3\t4\tdistant\n");
        assertEquals(List.of(new ActorQueryPair(1, 2), new ActorQueryPair(3, 4)), ExperimentPairFile.load(file));
        Files.writeString(file, "source_id\ttarget_id\n1\tx\n");
        assertTrue(assertThrows(IllegalArgumentException.class, () -> ExperimentPairFile.load(file))
                .getMessage().contains("line 2"));
    }
}
