package org.learningfromexperience.shopflow.notifications;

import org.learningfromexperience.shopflow.customers.Customer;
import org.learningfromexperience.shopflow.customers.CustomerRepository;
import org.learningfromexperience.shopflow.web.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
public class NotificationsController {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm:ss").withZone(ZoneId.systemDefault());

    private final MailServer mailServer;
    private final CustomerRepository customerRepository;

    public NotificationsController(MailServer mailServer, CustomerRepository customerRepository) {
        this.mailServer = mailServer;
        this.customerRepository = customerRepository;
    }

    @GetMapping("/api/customers/{customerId}/notifications")
    public List<EmailView> notifications(@PathVariable("customerId") String customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Unknown customer " + customerId));
        return mailServer.sentTo(customer.getEmail()).stream()
                .map(e -> new EmailView(e.to(), e.subject(), e.body(), TIME_FORMAT.format(e.sentAt())))
                .toList();
    }

    public record EmailView(String to, String subject, String body, String sentAt) {
    }
}
