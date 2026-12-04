package org.learningfromexperience.debugginglab.transactionimport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Imports the bank's daily transaction export into the ledger.
 */
public class TransactionImporter {

    private final TransactionParser parser = new TransactionParser();
    private final TransactionValidator validator = new TransactionValidator();
    private final List<Transaction> ledger = new ArrayList<>();

    public ImportSummary importFile(String classpathResource) {
        InputStream input = getClass().getClassLoader().getResourceAsStream(classpathResource);
        if (input == null) {
            throw new IllegalArgumentException("Transaction file not found: " + classpathResource);
        }
        int read = 0;
        int imported = 0;
        int rejected = 0;
        BigDecimal importedTotal = BigDecimal.ZERO;
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                read++;
                Optional<Transaction> parsed = parser.parse(line);
                if (parsed.isEmpty()) {
                    rejected++;
                    continue;
                }
                Transaction transaction = parsed.get();
                if (!validator.isValid(transaction)) {
                    rejected++;
                    continue;
                }
                ledger.add(transaction);
                imported++;
                importedTotal = importedTotal.add(transaction.amount());
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ImportSummary(read, imported, rejected, importedTotal);
    }

    public List<Transaction> ledger() {
        return List.copyOf(ledger);
    }
}
