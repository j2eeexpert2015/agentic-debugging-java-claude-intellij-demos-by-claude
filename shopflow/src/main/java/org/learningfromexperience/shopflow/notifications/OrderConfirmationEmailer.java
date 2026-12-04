package org.learningfromexperience.shopflow.notifications;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.text.NumberFormat;
import java.util.Locale;

@Component
public class OrderConfirmationEmailer {

    private final MailServer mailServer;

    public OrderConfirmationEmailer(MailServer mailServer) {
        this.mailServer = mailServer;
    }

    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        String total = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN")).format(event.total());
        mailServer.send(event.customerEmail(),
                "Your order #" + event.orderId() + " is confirmed!",
                "Hi " + event.customerName() + ", thank you for shopping with ShopFlow. "
                        + "Your order #" + event.orderId() + " for " + total + " is confirmed and will ship soon.");
    }
}
