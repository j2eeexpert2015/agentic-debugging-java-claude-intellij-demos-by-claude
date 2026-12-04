package org.learningfromexperience.shopflow.invoices;

import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderLine;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Renders a printable HTML invoice for an order.
 */
@Component
public class InvoiceRenderer {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMMM yyyy").withZone(ZoneId.systemDefault());

    public String render(CustomerOrder order) {
        NumberFormat money = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        StringBuilder rows = new StringBuilder();
        for (OrderLine line : order.getLines()) {
            rows.append("<tr><td>").append(escape(line.getProduct().getName())).append("</td>")
                    .append("<td class=\"num\">").append(line.getQuantity()).append("</td>")
                    .append("<td class=\"num\">").append(money.format(line.getUnitPrice())).append("</td>")
                    .append("<td class=\"num\">").append(money.format(line.getLineTotal())).append("</td></tr>");
        }
        BigDecimal total = order.getTotal();
        return """
                <!DOCTYPE html>
                <html lang="en"><head><meta charset="UTF-8"><title>Invoice #%d</title>
                <style>
                  body { font-family: "Segoe UI", Arial, sans-serif; color: #1d2433; max-width: 760px; margin: 40px auto; }
                  h1 { color: #14213d; margin-bottom: 0; } .brand span { color: #fca311; }
                  table { width: 100%%; border-collapse: collapse; margin-top: 24px; }
                  th, td { padding: 10px; border-bottom: 1px solid #e3e6ec; text-align: left; }
                  th { background: #f4f6f9; } .num { text-align: right; } .total td { font-weight: 700; font-size: 18px; }
                </style></head>
                <body>
                  <h1 class="brand">Shop<span>Flow</span></h1>
                  <h2>Invoice #%d</h2>
                  <p>Billed to: <strong>%s</strong> (%s)<br>Date: %s</p>
                  <table>
                    <tr><th>Item</th><th class="num">Qty</th><th class="num">Unit price</th><th class="num">Amount</th></tr>
                    %s
                    <tr class="total"><td colspan="3">Total</td><td class="num">%s</td></tr>
                  </table>
                </body></html>
                """.formatted(order.getId(), order.getId(),
                escape(order.getCustomer().getName()), escape(order.getCustomer().getEmail()),
                DATE_FORMAT.format(order.getCreatedAt()), rows, money.format(total));
    }

    private static String escape(String text) {
        return HtmlUtils.htmlEscape(text);
    }
}
