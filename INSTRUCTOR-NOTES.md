# Instructor notes (solutions branch)

This branch contains the fixes for every lesson. The `main` branch has the problems; students work there.

What to expect on this branch:

| Check | On `main` | On `solutions` |
|---|---|---|
| `mvnw.cmd verify -Pscenario-checks` | All pass (every problem reproduces) | **Fail**: each check confirms a problem that no longer exists |
| Browser tests tagged `lesson-symptoms` | Fail | Pass |
| Capstone browser test `cartOrderAppearsInMyOrdersForAsha` | Fails | Passes |
| Other browser tests | Pass | Pass |
| `CampaignServiceTest` + `LoyaltyPointsCalculatorTest` in IntelliJ ("All ShopFlow tests") | `LoyaltyPointsCalculatorTest` fails | Pass |

## Lesson by lesson

### Lessons 1–5: the order failed, but it's in My Orders

- **Symptom:** checkout fails for stock, yet the order is Placed and the other items' stock went down.
- **Root cause:** `OrderService.placeOrder()` has no transaction and calls `this.saveOrderAndReserveStock()`, which is
  `@Transactional`. A call through `this` bypasses the Spring proxy, so no transaction starts: the order save and each
  stock reservation commit on their own before the missing stock is detected.
- **Debugger evidence:** pause in `saveOrderAndReserveStock`: the call stack has no `TransactionInterceptor`;
  `TransactionSynchronizationManager.isActualTransactionActive()` evaluates to `false`.
- **Fix:** `checkout/CheckoutTransaction.placeOrder()` (new bean, `@Transactional`) does the whole checkout;
  `OrderService` calls it through the proxy.

### Lesson 6: the West price is wrong

- **Symptom:** a region shows the prices of the region looked at first.
- **Root cause:** `PriceKey.equals()` and `hashCode()` use only `productId`. The `@Cacheable` price cache treats
  (headphones, EAST) and (headphones, WEST) as the same key.
- **Debugger evidence:** a breakpoint inside `PricingService.priceFor` is not hit for the second region; evaluating
  `new PriceKey("P-HEADPHONES", Region.EAST).equals(new PriceKey("P-HEADPHONES", Region.WEST))` gives `true`.
- **Fix:** `pricing/PriceKey.java`: `equals` and `hashCode` include `region`.

### Lesson 7: a test that passes alone but fails in the full run

- **Symptom:** `LoyaltyPointsCalculatorTest` expects 72 points and gets 144, only in the full run.
- **Root cause:** `CampaignServiceTest` starts a "Double points weekend" campaign on the shared `CampaignService`
  singleton (Spring caches the test application context between test classes) and never ends it. Test classes run
  in class-name order (`junit-platform.properties`), so it always runs just before the calculator test.
- **Debugger evidence:** in the failing test, `campaignService.pointsMultiplier()` is 2 and `activeCampaign()` is
  "Double points weekend"; a breakpoint in `CampaignService.startCampaign` shows who set it.
- **Fix:** `CampaignServiceTest` ends the campaign in `@AfterEach`.

### Lesson 8: one wrong discount among 1,000 customers

- **Symptom:** Gold customer CUST-0427 (7 years) gets 2% instead of 17%.
- **Root cause:** in `customers.csv`, CUST-0427's tier is `GOLD` followed by a non-breaking space (U+00A0).
  `DiscountCalculator` calls `tier.trim()`, but `trim()` (and `strip()`) don't remove U+00A0, so the `switch`
  falls to `default -> 0`.
- **Debugger evidence:** conditional breakpoint in `DiscountCalculator.calculate` on
  `customer.customerId().equals("CUST-0427")`; `customer.tier().length()` is 5, `(int) customer.tier().charAt(4)`
  is 160.
- **Fix:** `CustomerFileReader.normaliseTier()` replaces U+00A0 with a space, then strips and upper-cases.

### Lesson 9 (part 1): one transaction disappears without an error

- **Symptom:** read 200, imported 199, rejected 0.
- **Root cause:** `TXN-0116` is dated 2026-02-29, which does not exist (2026 is not a leap year).
  `LocalDate.parse` throws `DateTimeParseException`; `TransactionParser` catches it, logs at FINE (not shown) and
  returns empty; `TransactionImporter` skips empty results without counting them.
- **Debugger evidence:** exception breakpoint on `java.time.format.DateTimeParseException` (caught exceptions on):
  it stops in `TransactionParser.parse` with `line` = the TXN-0116 row.
- **Fix:** the importer counts unparseable lines as rejected; the parser logs them as warnings. Result: read 200,
  imported 199, rejected 1, with a warning naming the line.

### Lesson 9 (part 2): the invoice download fails

- **Symptom:** HTTP 500 on any invoice; My Orders works.
- **Root cause:** `InvoiceService.orderForInvoice` loads the order in a read-only transaction; `InvoiceRenderer`
  then reads `order.getLines()` after that transaction has closed (open-in-view is off):
  `LazyInitializationException`.
- **Debugger evidence:** exception breakpoint on `org.hibernate.LazyInitializationException`: it stops in
  `InvoiceRenderer.render`; the stack shows no transaction around the call.
- **Fix:** `OrderRepository.findForInvoice` fetches customer, lines and products in one query.

### Lesson 10: "order confirmed" email for an order that doesn't exist

- **Symptom:** a declined Buy now creates no order, but the confirmation email was sent.
- **Root cause:** `OrderConfirmationEmailer` uses `@EventListener`, which runs immediately when the event is
  published, inside the transaction and before the payment. The payment then fails and the transaction rolls back,
  but the email has already gone.
- **Debugger evidence:** breakpoints in `OrderConfirmationEmailer.onOrderPlaced` and `PaymentService.charge`: the
  email breakpoint is hit first, with an active transaction.
- **Fix:** `@TransactionalEventListener(phase = AFTER_COMMIT)`.

### Lesson 11: My Orders runs too many SQL queries

- **Symptom:** about 49 select statements for Asha's 40 orders (1 + 40 + 8).
- **Root cause:** `OrderHistoryService` loads the orders, then each order's lazy `lines` and each line's lazy
  `product` one by one (N+1).
- **Debugger evidence:** a breakpoint in `toView` with the SQL log open: every iteration adds a select for that
  order's lines.
- **Fix:** two queries: the ids of the 40 most recent orders, then those orders with lines and products
  (`@EntityGraph`).

### Lesson 12: one checkout, two orders

- **Symptom:** a large checkout that the browser retries creates the same order twice.
- **Root cause:** `OrderService` checks the Idempotency-Key at the start but only stores it after the 3-second risk
  review and the save. A retry that arrives in that window does not find the key.
- **Debugger evidence:** breakpoint on `checkoutRequests.orderFor(...)`: both requests pass it with an empty result.
- **Fix:** `CheckoutRequestRegistry.claim()` claims the key atomically (`putIfAbsent`) before any work; a retry
  waits for the first checkout and returns its order.

### Lesson 13: debug an application you have never seen (Spring Petclinic)

Separate repository (a copy of Spring Petclinic, port 8081). The problem is not marked anywhere in it.

- **Symptom:** a visit booked for tomorrow is listed with today's date on the owner page.
- **Root cause:** `owner/VisitDateConverter` (a JPA `AttributeConverter` on `Visit.date`) "stores visit dates in UTC":
  it takes the start of the booked day in the clinic's zone (Asia/Kolkata, UTC+5:30), converts that instant to
  UTC and keeps the UTC date, which is the previous day. Reading converts back without any zone, so the shift
  stays. It happens in every time zone, because the clinic zone is fixed.
- **Debugger evidence:** breakpoint in `VisitController.processNewVisitForm`: `visit.getDate()` is tomorrow;
  breakpoint in `VisitDateConverter.convertToDatabaseColumn`: `visitDate` is tomorrow, `utcDate` is today.
- **Fix:** a date without a time has no time zone: store it as it is (`return Date.valueOf(visitDate);`), or remove
  the converter.

### Lesson 14 (capstone): Asha's new order is missing from My Orders

- **Symptom:** the browser test `cartOrderAppearsInMyOrdersForAsha` fails; the same test for Ravi passes.
- **Root cause:** `OrderRepository.findTop40ByCustomerIdOrderByCreatedAt` sorts ascending, so it returns the 40
  *oldest* orders. Asha has exactly 40 older orders, so her new one is cut off; Ravi has 1, so his fits.
- **Debugger evidence:** breakpoint in `OrderHistoryService.ordersOf`: the repository returns 40 orders and the
  newest id is not among them.
- **Fix:** newest first (`order by createdAt desc`), together with the lesson 11 fix.
- **Verification:** rerun the `checkout` browser tests: both pass.
