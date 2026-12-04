package org.learningfromexperience.debugginglab.discountbatch;

import org.learningfromexperience.debugginglab.support.Money;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Year-end discount batch: calculates the loyalty discount of every customer in the CRM export
 * and prints a summary with the finance team's spot checks.
 */
public class DiscountBatchApplication {

    static final String CUSTOMER_FILE = "discountbatch/customers.csv";

    /** Customers the finance team checks by hand after every run. */
    static final List<String> SPOT_CHECKS = List.of("CUST-0001", "CUST-0427", "CUST-0900");

    public static void main(String[] args) {
        List<DiscountResult> results = run();
        BigDecimal totalDiscount = results.stream().map(DiscountResult::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
        System.out.println("Discount batch finished: " + results.size() + " customers, total discount "
                + Money.format(totalDiscount));
        System.out.println();
        System.out.println("Spot checks");
        System.out.println("-----------");

        Map<String, DiscountResult> byId = results.stream()
                .collect(Collectors.toMap(r -> r.customer().customerId(), Function.identity()));
        for (String customerId : SPOT_CHECKS) {
            DiscountResult result = byId.get(customerId);
            Customer customer = result.customer();
            System.out.printf("%s  %-16s %-7s %2d years  order %16s  discount %2d%%  %14s%n",
                    customer.customerId(), customer.name(), customer.tier(), customer.yearsActive(),
                    Money.format(customer.orderTotal()), result.percent(), Money.format(result.amount()));
        }
    }

    static List<DiscountResult> run() {
        List<Customer> customers = new CustomerFileReader().read(CUSTOMER_FILE);
        DiscountCalculator calculator = new DiscountCalculator();
        return customers.stream().map(calculator::calculate).toList();
    }
}
