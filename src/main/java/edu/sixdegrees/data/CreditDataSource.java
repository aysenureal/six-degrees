package edu.sixdegrees.data;

import edu.sixdegrees.model.Credit;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface CreditDataSource {
    List<Credit> load(Path path) throws IOException;
}
