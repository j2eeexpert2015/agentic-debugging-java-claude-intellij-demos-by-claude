package org.learningfromexperience.debugginglab.discountbatch;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the customer export (customerId,name,tier,yearsActive,orderTotal) produced by the CRM every night.
 */
public class CustomerFileReader {

    public List<Customer> read(String classpathResource) {
        InputStream input = getClass().getClassLoader().getResourceAsStream(classpathResource);
        if (input == null) {
            throw new IllegalArgumentException("Customer file not found: " + classpathResource);
        }
        List<Customer> customers = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] fields = line.split(",", -1);
                customers.add(new Customer(
                        fields[0].trim(),
                        fields[1].trim(),
                        normaliseTier(fields[2]),
                        Integer.parseInt(fields[3].trim()),
                        new BigDecimal(fields[4].trim())));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return customers;
    }

    /**
     * Fix for lesson 8: spreadsheet and CRM exports can contain a non-breaking space (U+00A0), which neither
     * trim() nor strip() removes. Turn it into a normal space first, then strip.
     */
    static String normaliseTier(String rawTier) {
        return rawTier.replace('\u00A0', ' ').strip().toUpperCase(java.util.Locale.ROOT);
    }
}
