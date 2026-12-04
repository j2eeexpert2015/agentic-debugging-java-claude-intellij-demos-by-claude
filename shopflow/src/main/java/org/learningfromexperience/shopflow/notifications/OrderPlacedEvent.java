package org.learningfromexperience.shopflow.notifications;

import java.math.BigDecimal;

public record OrderPlacedEvent(Long orderId, String customerName, String customerEmail, BigDecimal total) {
}
