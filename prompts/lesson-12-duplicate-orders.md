# Lesson 12: One checkout, two orders

## What you see in ShopFlow

1. Click **Reset demo data** and choose **Ravi Kumar**.
2. Add **4 × Smart Watch** to the cart (₹17,996.00) and click **Place order**.
3. After a moment the shop says "This is taking longer than usual, retrying…", then "Order #… placed".
4. Open **My Orders**: the same order appears **twice**, and the Smart Watch stock went down by 8 instead of 4.

ShopFlow sends an `Idempotency-Key` header with every checkout and sends the same key again when it retries,
so a retry should never create a second order.

## Prompt for Claude Code

```
In ShopFlow, large checkouts sometimes create the same order twice. The browser sends an Idempotency-Key
header with each checkout and retries with the same key when the first attempt takes longer than 2.5
seconds. The server is supposed to return the existing order for a key it has already seen.

Reproduce it yourself: start the ShopFlow application (module shopflow) in debug mode, wait until it is
ready (see below), then reset the demo data with POST http://localhost:8081/api/demo/reset, then send this
request to POST http://localhost:8081/api/orders with the header "Idempotency-Key: lesson-12", and send the
same request with the same key again about one second later, while the first one is still running:
{"customerId":"C-1002","region":"NORTH","items":[{"productId":"P-WATCH","quantity":4}]}
Then check GET http://localhost:8081/api/customers/C-1002/orders.

Ready means that GET http://localhost:8081/api/demo/ready returns HTTP 200 with status READY. Check it about
once a second, for at most 60 seconds once the debug session is running, and send no other request before then.
Don't wait with a fixed sleep instead. If it is still not ready, stop and report the last response and the
application console.

Debug it with the IntelliJ IDEA debugger and find out why the second request creates another order instead
of returning the first one. Don't modify the code. Stop the application when you are done.
```
