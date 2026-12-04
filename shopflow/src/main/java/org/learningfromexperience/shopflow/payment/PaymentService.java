package org.learningfromexperience.shopflow.payment;

import org.learningfromexperience.shopflow.customers.Customer;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Charges the customer's saved card. Stands in for the payment provider, which declines charges above the card limit.
 */
@Service
public class PaymentService {

    public void charge(Customer customer, BigDecimal amount) {
        if (amount.compareTo(customer.getCardLimit()) > 0) {
            throw new PaymentDeclinedException("Payment declined by the bank");
        }
    }
}
