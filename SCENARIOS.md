# Scenarios

Each lesson of the course investigates one problem in these applications. This page describes what you
see, not why it happens: finding the cause is the lesson.

Before each scenario, click **Reset demo data** in ShopFlow (or call `POST http://localhost:8081/api/demo/reset`)
so the shop is in its known starting state.

Right after a start, ShopFlow already accepts requests while it is still loading the demo data. Scripts and
agents should first poll `GET http://localhost:8081/api/demo/ready`, with a time limit, until it returns `200`.
Until then a reset is refused with `503`.

| Lesson | Application | What you see | Prompt |
|---|---|---|---|
| 1–5 | ShopFlow | A checkout fails because an item is out of stock, yet the order appears in My Orders as Placed and the stock of the other items goes down | [lesson-01-failed-order.md](prompts/lesson-01-failed-order.md) |
| 6 | ShopFlow | The West price of a product shows the East price (or the other way round), depending on which region was looked at first | [lesson-06-regional-price.md](prompts/lesson-06-regional-price.md) |
| 7 | ShopFlow tests | `LoyaltyPointsCalculatorTest` passes on its own but fails in the full test run (expected 72, was 144) | [lesson-07-loyalty-test.md](prompts/lesson-07-loyalty-test.md) |
| 8 | Debugging Lab: discount batch | Of 1,000 customers, Gold customer CUST-0427 (7 years) gets 2% instead of 17% | [lesson-08-discount-batch.md](prompts/lesson-08-discount-batch.md) |
| 9 (part 1) | Debugging Lab: transaction import | 200 transactions read, 199 imported, 0 rejected, and no error | [lesson-09-transaction-import.md](prompts/lesson-09-transaction-import.md) |
| 9 (part 2) | ShopFlow | My Orders shows the orders correctly, but downloading an invoice fails with HTTP 500 | [lesson-09-invoice.md](prompts/lesson-09-invoice.md) |
| 10 | ShopFlow | A Buy now payment is declined and no order is created, but the customer gets an "order confirmed" email | [lesson-10-confirmation-email.md](prompts/lesson-10-confirmation-email.md) |
| 11 | ShopFlow | My Orders runs a long list of SQL statements for a customer with many orders | [lesson-11-order-history-queries.md](prompts/lesson-11-order-history-queries.md) |
| 12 | ShopFlow | A large checkout that is retried creates the same order twice | [lesson-12-duplicate-orders.md](prompts/lesson-12-duplicate-orders.md) |
| 14 (capstone) | ShopFlow browser tests | The Playwright test `cartOrderAppearsInMyOrdersForAsha` fails: Asha's new order is missing from My Orders, while the same test for Ravi passes | [lesson-14-capstone.md](prompts/lesson-14-capstone.md) |

More scenarios are added as the course grows.

## Demo data after a reset

**Customers**

| ID | Name | Email | Past orders | Saved card limit (Buy now) |
|---|---|---|---|---|
| C-1001 | Asha Verma | asha@example.com | 40 | ₹1,00,000 |
| C-1002 | Ravi Kumar | ravi@example.com | 1 | ₹4,000 |

**Products** (list prices; regional prices add the region's surcharge)

| ID | Name | List price | Stock |
|---|---|---|---|
| P-HEADPHONES | Wireless Headphones | ₹2,999.00 | 1 |
| P-WATCH | Smart Watch | ₹4,499.00 | 12 |
| P-BACKPACK | Laptop Backpack | ₹1,299.00 | 25 |
| P-KEYBOARD | Mechanical Keyboard | ₹3,199.00 | 8 |
| P-MOUSE | Ergonomic Mouse | ₹899.00 | 40 |
| P-HUB | USB-C Hub | ₹1,599.00 | 3 |
| P-SPEAKER | Bluetooth Speaker | ₹2,499.00 | 15 |
| P-WEBCAM | Full HD Webcam | ₹2,199.00 | 6 |

**Delivery regions**

| Region | Surcharge on the list price |
|---|---|
| North | 0% |
| South | 3% |
| East | 0% |
| West | 5% |

**Other rules**

- Cart orders are paid on delivery. **Buy now** charges the customer's saved card at once.
- Orders above ₹15,000 are reviewed by the risk provider, which takes about 3 seconds.
- Customers earn one loyalty point per full ₹100 of an order.
- Emails the shop sends appear under **Notifications**.

## Debugging Lab

Plain Java programs without a server. Run them with the IntelliJ IDEA run configurations, or from a terminal:

| Program | Run configuration | Terminal (Windows) | Data |
|---|---|---|---|
| Discount batch | **Discount batch** | `mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.discountbatch.DiscountBatchApplication` | `debugging-lab/src/main/resources/discountbatch/customers.csv` (1,000 customers) |
| Transaction import | **Transaction import** | `mvnw.cmd -q -pl debugging-lab exec:java -Dexec.mainClass=org.learningfromexperience.debugginglab.transactionimport.TransactionImportApplication` | `debugging-lab/src/main/resources/transactionimport/transactions.csv` (200 transactions) |

Discount rules: Gold 15%, Silver 10%, Bronze 5%, no tier 0%; plus 2% for customers with 5 or more years.

## ShopFlow API

| Method and path | What it does |
|---|---|
| `GET /api/products?region=WEST` | Catalog with prices for a delivery region (default `NORTH`) and stock |
| `GET /api/regions` | Delivery regions |
| `GET /api/customers` | Customers |
| `POST /api/orders` | Cart checkout. Optional header `Idempotency-Key`. Body: `{"customerId":"C-1002","region":"NORTH","items":[{"productId":"P-BACKPACK","quantity":1}]}` |
| `POST /api/orders/buy-now` | Buy one product and pay with the saved card. Body: `{"customerId":"C-1002","productId":"P-WATCH","quantity":1,"region":"NORTH"}` |
| `GET /api/customers/{customerId}/orders` | A customer's orders, newest first, with loyalty points |
| `GET /api/orders/{orderId}/invoice` | Printable HTML invoice |
| `GET /api/customers/{customerId}/notifications` | Emails sent to a customer, newest first |
| `GET /api/demo/ready` | `200` `{"status":"READY"}` once the demo data loaded at start-up is committed, `503` `{"status":"INITIALIZING"}` before that |
| `POST /api/demo/reset` | Puts the demo data back to its starting state. Resets run one at a time; `503` while the start-up load is not committed |
