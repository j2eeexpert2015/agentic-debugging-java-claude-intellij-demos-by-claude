# Lesson 6: The West price is wrong (autonomous and guided debugging)

## What you see in ShopFlow

1. Click **Reset demo data**.
2. Set **Deliver to** to **East**: Wireless Headphones cost **₹2,999.00**.
3. Switch **Deliver to** to **West**: the headphones still cost **₹2,999.00**. West prices include a 5% delivery surcharge, so the price should be **₹3,149.00**.
4. Click **Reset demo data**, choose **West** first: now West shows ₹3,149.00, and switching to **East** shows ₹3,149.00 too.

The price a customer sees depends on which region was looked at first.

## Prompt for Claude Code: guided (the agent asks you to act in the UI)

Start ShopFlow yourself before you paste this:

```
In ShopFlow (http://localhost:8081), product prices depend on the delivery region: West adds 5%, South 3%.
After I look at the catalog for East and then switch to West, West shows the East prices. If I reset the
demo data and look at West first, East then shows the West prices.

Debug it with the IntelliJ IDEA debugger. ShopFlow is already running in debug mode. Set your breakpoints,
then tell me exactly what to click in the browser, wait for me to say "done", and continue from there.
Find out why a region shows another region's prices. Don't modify the code.
```

## Prompt for Claude Code: autonomous

Paste this with ShopFlow not running:

```
In ShopFlow, product prices depend on the delivery region: West adds 5%, South 3%. After the catalog is
loaded for East, loading it for West shows the East prices.

Reproduce it yourself: start the ShopFlow application (module shopflow) in debug mode, reset the demo data
with POST http://localhost:8081/api/demo/reset, then call GET http://localhost:8081/api/products?region=EAST
and after that GET http://localhost:8081/api/products?region=WEST, and compare the Wireless Headphones price.

Debug it with the IntelliJ IDEA debugger and find out why West shows the East price. Don't modify the code.
Stop the application when you are done.
```
