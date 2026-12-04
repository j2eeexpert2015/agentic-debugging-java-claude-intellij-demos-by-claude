package org.learningfromexperience.shopflow.notifications;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Stands in for the shop's external mail provider: once an email is handed over, it has been sent.
 * The demo keeps the sent emails in memory so they can be shown on the Notifications page.
 */
@Component
public class MailServer {

    private final List<SentEmail> outbox = Collections.synchronizedList(new ArrayList<>());

    public void send(String to, String subject, String body) {
        outbox.add(new SentEmail(to, subject, body, Instant.now()));
    }

    public List<SentEmail> sentTo(String address) {
        synchronized (outbox) {
            List<SentEmail> emails = new ArrayList<>(outbox.stream().filter(e -> e.to().equals(address)).toList());
            Collections.reverse(emails);
            return emails;
        }
    }

    public int sentCount() {
        return outbox.size();
    }

    public void clear() {
        outbox.clear();
    }

    public record SentEmail(String to, String subject, String body, Instant sentAt) {
    }
}
