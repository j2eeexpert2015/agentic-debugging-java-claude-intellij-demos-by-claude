# Lesson 8: One wrong discount among 1,000 customers (conditional breakpoints)

## What you see

1. Run the **Discount batch** run configuration (module `debugging-lab`).
2. It processes 1,000 customers and prints the finance team's spot checks:
   - CUST-0001, Silver, 3 years: **10%** (correct)
   - CUST-0427, Gold, 7 years: **2%**
   - CUST-0900, Gold, 9 years: **17%** (correct)

Gold customers get 15%, plus 2% after 5 years with the shop, so CUST-0427 should get **17%** like CUST-0900.
The customer file looks the same for both customers.

## Prompt for Claude Code

```
The year-end discount batch in the debugging-lab module (DiscountBatchApplication, run configuration
"Discount batch") calculates the loyalty discount for 1,000 customers. Gold customers get 15%, plus 2% after
5 or more years. Customer CUST-0427 is a Gold customer with 7 years, but gets 2% instead of 17%. Customer
CUST-0900, also Gold, gets the correct 17%.

Debug it with the IntelliJ IDEA debugger and find out why CUST-0427 gets the wrong discount. The batch
processes 1,000 customers, so only stop where it matters. Don't modify the code or the data.
```
