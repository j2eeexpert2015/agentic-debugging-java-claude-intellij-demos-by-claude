# Lesson 14 (capstone): From failing Playwright test to verified bug fix

## What you see

The browser tests run in CI. One of them has started to fail:

```
mvnw.cmd -pl e2e-playwright -am verify -Pe2e-playwright -De2e.areas=checkout
```

- `FunctionalPlaywrightTest.cartOrderAppearsInMyOrdersForAsha` **fails**: Asha places an order, the shop says
  "Order #… placed", but the order is not in her My Orders.
- `FunctionalPlaywrightTest.cartOrderAppearsInMyOrdersForRavi` **passes**: the same steps for Ravi work.

You can see the same thing by hand in ShopFlow: choose Asha Verma, add any product, Place order, open My Orders.

In IntelliJ IDEA, tick the `e2e-playwright` profile in the Maven tool window and reload, so the module and its
tests are available (see README, "Browser tests").

This is the first lesson where the agent is allowed to change code.

## Prompt for Claude Code

```
In the e2e-playwright module, the browser test FunctionalPlaywrightTest.cartOrderAppearsInMyOrdersForAsha
fails: Asha places an order, the shop confirms "Order #… placed", but the order is missing from her My Orders
page. The same test for Ravi (cartOrderAppearsInMyOrdersForRavi) passes. The test starts ShopFlow itself, so
the browser test and the application run in the same JVM.

1. Run the failing test in debug mode with the IntelliJ IDEA debugger and find the root cause in ShopFlow.
   Show the evidence from the debugger before you change anything.
2. Make the smallest fix in ShopFlow's main code. Don't change the test.
3. Verify: run the checkout browser tests again and confirm both pass.
4. Summarise the cause, the fix and the verification.
```
