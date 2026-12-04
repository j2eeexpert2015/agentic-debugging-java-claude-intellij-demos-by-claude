package org.learningfromexperience.shopflow.checkout;

import java.util.List;

public record PlaceOrderRequest(String customerId, List<Item> items, String region) {

    public PlaceOrderRequest(String customerId, List<Item> items) {
        this(customerId, items, null);
    }

    public record Item(String productId, int quantity) {
    }
}
