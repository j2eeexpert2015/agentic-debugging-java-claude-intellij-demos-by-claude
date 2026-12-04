# Lesson 9 (part 1): One transaction disappears without an error

## What you see

1. Run the **Transaction import** run configuration (module `debugging-lab`).
2. It prints:
   - Read: **200**
   - Imported: **199**
   - Rejected: **0**

One transaction was read but neither imported nor rejected, and no error appears anywhere.

## Prompt for Claude Code

```
The daily transaction import in the debugging-lab module (TransactionImportApplication, run configuration
"Transaction import") reports: read 200, imported 199, rejected 0. One transaction is missing from the ledger,
but it was not rejected and no error is shown.

Debug it with the IntelliJ IDEA debugger, using an exception breakpoint, and find out which transaction goes
missing and why. Don't modify the code or the data.
```
