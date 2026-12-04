# Lesson 9 (part 2): The invoice download fails

## What you see in ShopFlow

1. Click **Reset demo data** and open **My Orders**.
2. Every order shows correctly: items, total, status.
3. Click **Invoice** on any order: the browser shows an error page with status **500**.

## Prompt for Claude Code

```
In ShopFlow, My Orders shows every order correctly, but downloading the invoice of an order fails with
HTTP 500.

Reproduce it yourself: start the ShopFlow application (module shopflow) in debug mode, wait until it is
ready (see below), then reset the demo data with POST http://localhost:8081/api/demo/reset, find an order of
customer C-1002 with GET http://localhost:8081/api/customers/C-1002/orders, then request its invoice with
GET http://localhost:8081/api/orders/{orderId}/invoice.

Ready means that GET http://localhost:8081/api/demo/ready returns HTTP 200 with status READY. Check it about
once a second, for at most 60 seconds once the debug session is running, and send no other request before then.
Don't wait with a fixed sleep instead. If it is still not ready, stop and report the last response and the
application console.

Debug it with the IntelliJ IDEA debugger, using an exception breakpoint, and find out why the invoice fails
while the order list works. Don't modify the code. Stop the application when you are done.
```
