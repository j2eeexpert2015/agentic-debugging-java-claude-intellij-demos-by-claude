# Lesson 11: My Orders runs too many SQL queries

## What you see in ShopFlow

1. Click **Reset demo data**, choose **Asha Verma** (40 past orders) and open **My Orders**.
2. The page is correct, but the console of the running application shows a long list of `select` statements
   for that single page.
3. Choose **Ravi Kumar** (1 order): only a handful of statements.

The number of statements grows with the number of orders.

## Prompt for Claude Code

```
In ShopFlow, the My Orders page shows the right data, but loading it for a customer with many orders runs
far more SQL statements than it should; the number grows with the number of orders. The application logs
every SQL statement to its console.

Reproduce it yourself: start the ShopFlow application (module shopflow) in debug mode, wait until it is
ready (see below), then reset the demo data with POST http://localhost:8081/api/demo/reset, then load the
orders of customer C-1001 (40 orders) with GET http://localhost:8081/api/customers/C-1001/orders and count
the select statements in the console.

Ready means that GET http://localhost:8081/api/demo/ready returns HTTP 200 with status READY. Check it about
once a second, for at most 60 seconds once the debug session is running, and send no other request before then.
Don't wait with a fixed sleep instead. If it is still not ready, stop and report the last response and the
application console.

Debug it with the IntelliJ IDEA debugger and find out where the extra statements come from. Don't modify the
code. Stop the application when you are done.
```
