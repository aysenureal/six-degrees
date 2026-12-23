
package edu.sixdegrees.data;

import edu.sixdegrees.model.Credit;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractList;
import java.util.List;
import java.util.RandomAccess;

public final class TsvCreditDataSource implements CreditDataSource {
    private static final String EXPECTED_HEADER =
            "movie_id\tmovie_title\tyear\tactor_id\tactor_name\tbilling_order";

    @Override
    public List<Credit> load(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("path must not be null");
        }
        Credit[] buffer = new Credit[4096];
        int count = 0;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String header = reader.readLine();
            if (header == null || !header.trim().equals(EXPECTED_HEADER)) {
                throw new IllegalArgumentException("Invalid or missing TSV header at line 1");
            }

            String line;
            int lineNum = 1;
            while ((line = reader.readLine()) != null) {
                lineNum++;
                if (line.isBlank()) {
                    continue;
                }
                String[] cols = line.split("\t", -1);
                if (cols.length != 6) {
                    throw new IllegalArgumentException("Malformed row at line " + lineNum);
                }

                int movieId;
                int year;
                int actorId;
                int billingOrder;

                try {
                    movieId = Integer.parseInt(cols[0].trim());
                    if (cols[2].trim().isEmpty()) {
                        throw new IllegalArgumentException("Year is empty at line " + lineNum);
                    }
                    year = Integer.parseInt(cols[2].trim());
                    actorId = Integer.parseInt(cols[3].trim());
                    billingOrder = cols[5].trim().isEmpty()
                            ? 0
                            : Integer.parseInt(cols[5].trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Invalid numeric value at line " + lineNum, e);
                }

                String movieTitle = cols[1].trim();
                String actorName = cols[4].trim();

                if (movieTitle.isEmpty() || actorName.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Movie title or actor name is empty at line " + lineNum);
                }

                if (count == buffer.length) {
                    Credit[] grown = new Credit[buffer.length * 2];
                    System.arraycopy(buffer, 0, grown, 0, count);
                    buffer = grown;
                }
             try {
                Credit credit = new Credit(
                        movieId, movieTitle, year, actorId, actorName, billingOrder);
                buffer[count++] = credit;
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Invalid credit at line " + lineNum + ": " + e.getMessage(),
                        e);
            }          
            
            }
        }

        Credit[] exact = new Credit[count];
        System.arraycopy(buffer, 0, exact, 0, count);
        return new ImmutableArrayList<>(exact);
    }

    private static final class ImmutableArrayList<E> extends AbstractList<E> implements RandomAccess {
        private final E[] data;

        ImmutableArrayList(E[] data) {
            this.data = data;
        }

        @Override
        public E get(int index) {
            if (index < 0 || index >= data.length) {
                throw new IndexOutOfBoundsException("Index: " + index);
            }
            return data[index];
        }

        @Override
        public int size() {
            return data.length;
        }
    }
}
