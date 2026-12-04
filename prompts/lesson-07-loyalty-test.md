# Lesson 7: A test that passes alone but fails in the full run

## What you see in IntelliJ IDEA

1. Open `shopflow/src/test/java/org/learningfromexperience/shopflow/loyalty/LoyaltyPointsCalculatorTest.java`
   and run it: both tests pass.
2. Run the **All ShopFlow tests** run configuration: `LoyaltyPointsCalculatorTest.earnsOnePointPerFullHundredRupees`
   fails with `expected: <72> but was: <144>`.

Nothing in `LoyaltyPointsCalculatorTest` changed between the two runs.

(The two loyalty test classes are tagged `demo-failing`, so the normal Maven build leaves them out and stays green.
Run them from IntelliJ IDEA.)

## Prompt for Claude Code

```
In the shopflow module, LoyaltyPointsCalculatorTest passes when I run it on its own, but
earnsOnePointPerFullHundredRupees fails (expected 72, was 144) when I run the "All ShopFlow tests" run
configuration in IntelliJ IDEA.

Debug it with the IntelliJ IDEA debugger: run the tests in debug mode and find out why the same test gives a
different result in the full run. Don't modify the code.
```
