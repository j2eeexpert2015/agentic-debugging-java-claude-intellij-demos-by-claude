# Lesson 1: The order failed, but it's in My Orders

## What you see in ShopFlow

1. Click **Reset demo data**.
2. Choose **Ravi Kumar** in the customer list.
3. Add **1 × Laptop Backpack** and **2 × Wireless Headphones** to the cart (only 1 headphone set is in stock).
4. Click **Place order**: a red message says the checkout failed because there is not enough stock.
5. Open **My Orders**: the order is there anyway, with status **Placed**.
6. Back in the catalog, the Laptop Backpack stock has gone down from 25 to 24.

## Prompt for Claude Code

Paste this into Claude Code in IntelliJ IDEA's terminal, with the project open and ShopFlow not running:

```
In ShopFlow, when checkout fails because an item is out of stock, the order still appears in My Orders
with status Placed, and the stock of the other items in the cart goes down. A failed checkout should
leave no order and no stock change behind.

Reproduce it yourself: start the ShopFlow application (module shopflow) in debug mode, wait until it is
ready (see below), then reset the demo data with POST http://localhost:8081/api/demo/reset, then place this
order with POST http://localhost:8081/api/orders:
{"customerId":"C-1002","items":[{"productId":"P-BACKPACK","quantity":1},{"productId":"P-HEADPHONES","quantity":2}]}

Ready means that GET http://localhost:8081/api/demo/ready returns HTTP 200 with status READY. Check it about
once a second, for at most 60 seconds once the debug session is running, and send no other request before then.
Don't wait with a fixed sleep instead. If it is still not ready, stop and report the last response and the
application console.

Debug it with the IntelliJ IDEA debugger and find out why the failed checkout leaves the order and the
stock change behind. Don't modify the code. Stop the application when you are done.
```
