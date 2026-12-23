package edu.sixdegrees.data;

import edu.sixdegrees.model.Credit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TsvCreditDataSourceTest {
    private static final String HEADER =
            "movie_id\tmovie_title\tyear\tactor_id\tactor_name\tbilling_order";

    @TempDir
    Path tempDir;
    @Test
    void loadsValidRowsAndReturnsImmutableList() throws IOException {
        Path file = writeTsv(HEADER + "\n10\tFilm\t2001\t7\tAda Actor\t1\n");
        List<Credit> credits = new TsvCreditDataSource().load(file);
        assertEquals(1, credits.size());
        assertEquals(10, credits.get(0).movieId());
        assertEquals(2001, credits.get(0).year());
        assertEquals("Ada Actor", credits.get(0).actorName());
        assertThrows(UnsupportedOperationException.class, () -> credits.add(
                new Credit(11, "Other Film", 2002, 8, "Other Actor", 2)));
    }

    @Test
    void reportsLineForInvalidNumericText() throws IOException {
        Path file = writeTsv(HEADER + "\nnot-an-id\tFilm\t2001\t7\tAda Actor\t1\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new TsvCreditDataSource().load(file));

        assertTrue(error.getMessage().contains("line 2"));
    }

    @Test
    void reportsLineForModelValidationFailure() throws IOException {
        // Year 0 parses as an integer but Credit correctly rejects it.
        Path file = writeTsv(HEADER + "\n10\tFilm\t0\t7\tAda Actor\t1\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new TsvCreditDataSource().load(file));
        assertTrue(error.getMessage().contains("line 2"));
    }

    @Test
    void reportsHeaderAsLineOne() throws IOException {
        Path file = writeTsv("wrong\theader\n");

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new TsvCreditDataSource().load(file));

        assertTrue(error.getMessage().contains("line 1"));
    }

    private Path writeTsv(String content) throws IOException {
        Path file = tempDir.resolve("credits.tsv");
        Files.writeString(file, content);
        return file;
    }
}
