package org.learningfromexperience.debugginglab.transactionimport;

import org.learningfromexperience.debugginglab.support.Money;

/**
 * Daily import of the bank's transaction export into the ledger.
 */
public class TransactionImportApplication {

    static final String TRANSACTION_FILE = "transactionimport/transactions.csv";

    public static void main(String[] args) {
        ImportSummary summary = new TransactionImporter().importFile(TRANSACTION_FILE);
        System.out.println("Transaction import finished");
        System.out.println("---------------------------");
        System.out.println("Read:     " + summary.read());
        System.out.println("Imported: " + summary.imported());
        System.out.println("Rejected: " + summary.rejected());
        System.out.println("Imported total: " + Money.format(summary.importedTotal()));
    }
}
