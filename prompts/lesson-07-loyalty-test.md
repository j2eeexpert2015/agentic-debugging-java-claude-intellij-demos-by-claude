# Lesson 7: A test that passes alone but fails in the full run

## What you see in IntelliJ IDEA

1. Open `shopflow/src/test/java/org/learningfromexperience/shopflow/loyalty/LoyaltyPointsCalculatorTest.java`
   and run it: both tests pass.
2. Run the **All ShopFlow tests** run configuration: `LoyaltyPointsCalculatorTest.earnsOnePointPerFullHundredRupees`
   fails with `expected: <72> but was: <144>`.

Nothing in `LoyaltyPointsCalculatorTest` changed between the two runs.

(The two loyalty test classes are tagged `demo-failing`, so the normal Maven build leaves them out and stays green.
Run them from IntelliJ IDEA.)

**All ShopFlow tests** runs every ShopFlow test except those tagged `scenario-check`, which would run the loyalty
tests a second time and cause extra breakpoint hits. Test classes run in the order of their fully qualified names
(set in `shopflow/src/test/resources/junit-platform.properties`), so the result is the same on every run. The
scenario checks still run with `mvnw.cmd verify -Pscenario-checks`.

## Prompt for Claude Code

```
In the shopflow module, LoyaltyPointsCalculatorTest passes when I run it on its own, but
earnsOnePointPerFullHundredRupees fails (expected 72, was 144) when I run the "All ShopFlow tests" run
configuration in IntelliJ IDEA.

Debug it with the IntelliJ IDEA debugger: run the tests in debug mode and find out why the same test gives a
different result in the full run. Don't modify the code.
```
