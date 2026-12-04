package org.learningfromexperience.debugginglab.transactionimport;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Parses one line of the bank's transaction export: transactionId,date,account,amount,description.
 */
public class TransactionParser {

    private static final Logger LOG = Logger.getLogger(TransactionParser.class.getName());

    public Optional<Transaction> parse(String line) {
        String[] fields = line.split(",", -1);
        try {
            return Optional.of(new Transaction(
                    fields[0].trim(),
                    LocalDate.parse(fields[1].trim()),
                    fields[2].trim(),
                    new BigDecimal(fields[3].trim()),
                    fields[4].trim()));
        } catch (RuntimeException e) {
            LOG.log(Level.WARNING, "Rejected line that could not be parsed: " + line + " (" + e.getMessage() + ")");
            return Optional.empty();
        }
    }
}
