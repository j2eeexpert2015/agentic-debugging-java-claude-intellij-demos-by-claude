# Lesson 10: "Order confirmed" email for an order that doesn't exist

## What you see in ShopFlow

1. Click **Reset demo data** and choose **Ravi Kumar** (his saved card has a ₹4,000 limit).
2. Click **Buy now** on the **Smart Watch** (₹4,499.00): a red message says the payment was declined.
3. **My Orders** has no new order, and the Smart Watch stock is unchanged.
4. Open **Notifications**: Ravi received **"Your order #… is confirmed!"** for that order.

## Prompt for Claude Code

```
In ShopFlow, when a Buy now payment is declined, no order is created (correct), but the customer still
receives an "Your order #… is confirmed!" email for it.

Reproduce it yourself: start the ShopFlow application (module shopflow) in debug mode, wait until it is
ready (see below), then reset the demo data with POST http://localhost:8081/api/demo/reset, then buy with
POST http://localhost:8081/api/orders/buy-now:
{"customerId":"C-1002","productId":"P-WATCH","quantity":1,"region":"NORTH"}
Check the emails with GET http://localhost:8081/api/customers/C-1002/notifications.

Ready means that GET http://localhost:8081/api/demo/ready returns HTTP 200 with status READY. Check it about
once a second, for at most 60 seconds once the debug session is running, and send no other request before then.
Don't wait with a fixed sleep instead. If it is still not ready, stop and report the last response and the
application console.

Debug it with the IntelliJ IDEA debugger and find out why a confirmation email goes out for an order that
was never placed. Don't modify the code. Stop the application when you are done.
```
