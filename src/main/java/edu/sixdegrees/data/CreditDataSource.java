package edu.sixdegrees.data;

import edu.sixdegrees.model.Credit;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Reads the provided tab-separated cleaned credits file.
 * Responsible: Ayşenur. */
public interface CreditDataSource {
    /** Loads all credit rows.
 * @param path TSV file with movie_id, movie_title, year, actor_id, actor_name, billing_order columns.
 * @return rows in file order.
 * @throws IOException for file/format failures.
 * @throws IllegalArgumentException for malformed or missing headers/fields.
 * Responsible: Ayşenur. */
    List<Credit> load(Path path) throws IOException;
}
