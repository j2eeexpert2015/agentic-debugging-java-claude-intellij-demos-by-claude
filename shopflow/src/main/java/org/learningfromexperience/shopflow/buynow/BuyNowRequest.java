package org.learningfromexperience.shopflow.buynow;

public record BuyNowRequest(String customerId, String productId, int quantity, String region) {
}
