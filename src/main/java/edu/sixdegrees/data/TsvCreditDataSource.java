package edu.sixdegrees.data;

import edu.sixdegrees.model.Credit;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** TSV implementation of CreditDataSource; must parse quoted or escaped text according to documented data format, or reject unsupported rows clearly.
 * Responsible: Ayşenur. */
public final class TsvCreditDataSource implements CreditDataSource {
    /** Creates a stateless TSV reader.
 * Responsible: Ayşenur. */ public TsvCreditDataSource(){}
    /** {@inheritDoc} Parsing errors must identify the input line number.
 * Responsible: Ayşenur. */ public List<Credit> load(Path path) throws IOException {throw new UnsupportedOperationException("TODO: implement TSV parser");}
}
