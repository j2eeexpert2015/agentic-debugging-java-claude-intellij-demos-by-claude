# Agentic Debugging in Java with Claude Code & IntelliJ IDEA: demo applications

The applications used in the course **Agentic Debugging in Java with Claude Code & IntelliJ IDEA**
by Learning From Experience.

> **This is the `solutions` branch.** Every lesson's problem is fixed here. See
> [INSTRUCTOR-NOTES.md](INSTRUCTOR-NOTES.md) for each root cause and fix. Students work on the `main` branch.

Each application contains realistic problems that you investigate with Claude Code and the IntelliJ IDEA
debugger during the course.

## What's inside

| Folder | What it is |
|---|---|
| `shopflow/` | **ShopFlow**, a small online shop built with Spring Boot: catalog with regional prices, cart checkout, Buy now, orders, invoices, loyalty points and email notifications |
| `debugging-lab/` | **Debugging Lab**, plain Java programs without a server: a discount batch over 1,000 customers and a bank transaction import |
| `e2e-playwright/` | Optional browser tests for ShopFlow with **Playwright for Java** (JUnit 5) |
| `e2e-selenium/` | Optional browser tests for ShopFlow with **Selenium WebDriver** (JUnit 5, Chrome) |
| `prompts/` | The problem statement and Claude Code prompt for each lesson |
| `SCENARIOS.md` | What you see in each lesson, the demo data and the ShopFlow API |
| `.run/` | Shared IntelliJ IDEA run configurations: **ShopFlow**, **All ShopFlow tests**, **Discount batch** and **Transaction import** |

More modules are added as the course grows.

## Requirements

- JDK 21 or later
- IntelliJ IDEA 2026.3 or later
- Claude Code

## Open the project in IntelliJ IDEA

1. **File → Open…** and choose this folder (the one with the top-level `pom.xml`).
2. Trust the project and wait until the Maven import has finished.
3. The **ShopFlow** run configuration appears in the toolbar.

## Run ShopFlow

- In IntelliJ IDEA: run the **ShopFlow** configuration, then open http://localhost:8081
- From a terminal: `mvnw.cmd -pl shopflow spring-boot:run` on Windows, `./mvnw -pl shopflow spring-boot:run` on macOS and Linux

ShopFlow uses an in-memory database. Every start, and the **Reset demo data** button, put the shop back
into the same starting state (see [SCENARIOS.md](SCENARIOS.md)).

## Run the Debugging Lab programs

Use the **Discount batch** and **Transaction import** run configurations, or see [SCENARIOS.md](SCENARIOS.md)
for the terminal commands.

## Build

```
mvnw.cmd clean package
```

The normal build runs the regular tests only. Two kinds of tests are kept out of it:

- tests tagged `demo-failing`, which belong to a lesson and fail on purpose (run them from IntelliJ IDEA);
- tests tagged `scenario-check`, which confirm that every course scenario still reproduces. Run them with:

```
mvnw.cmd verify -Pscenario-checks
```

## Browser tests (optional)

`e2e-playwright` and `e2e-selenium` contain the same JUnit 5 browser tests, one module per tool. They are
optional: they are only part of the build when you switch on their Maven profile, so the normal build never
downloads a browser. Each test starts ShopFlow itself on a random port, so you don't need to start it first.

- **Playwright** downloads its own Chromium the first time it runs.
- **Selenium** uses your installed Google Chrome; Selenium Manager sets up the matching driver.
- On Windows, Playwright's Chromium needs the **Microsoft Visual C++ Redistributable**. If the first run warns
  that `msvcp140_1.dll` is missing, install it with
  `winget install --id Microsoft.VCRedist.2015+.x64 -e` (or download `vc_redist.x64.exe` from Microsoft).

Run all browser tests:

```
mvnw.cmd -pl e2e-playwright -am verify -Pe2e-playwright
mvnw.cmd -pl e2e-selenium -am verify -Pe2e-selenium
```

Run only some areas with `-De2e.areas=` (comma-separated JUnit tags), and watch the browser with `-De2e.headed=true`:

```
mvnw.cmd -pl e2e-playwright -am verify -Pe2e-playwright -De2e.areas=checkout,pricing -De2e.headed=true
```

| Area tag | What it covers |
|---|---|
| `catalog` | Products, prices, stock badges |
| `pricing` | Regional prices |
| `cart` | Adding, changing and totalling cart lines |
| `checkout` | Cart checkout and the order in My Orders |
| `buy-now` | Buy now with the saved card |
| `orders` | My Orders: orders, loyalty points, invoice links |
| `customers` | Switching between Asha and Ravi |
| `loyalty` | Loyalty points |
| `notifications` | Order confirmation emails |
| `reset` | Reset demo data |
| `capstone` | The test used in the capstone lesson |
| `lesson-symptoms` | The correct behaviour for each lesson whose problem shows in the browser |
| `e2e` | All of the above (the default) |

On the `main` branch the problems are there on purpose, so some tests **fail by design**: every test tagged
`lesson-symptoms`, and the capstone test `cartOrderAppearsInMyOrdersForAsha`. On the `solutions` branch all
browser tests pass.

**In IntelliJ IDEA:** open the **Maven** tool window, tick the `e2e-playwright` and/or `e2e-selenium` profile
under **Profiles**, and reload the project. The modules then appear and you can run or debug any test from the
editor.

## Licence

[Apache License 2.0](LICENSE)
