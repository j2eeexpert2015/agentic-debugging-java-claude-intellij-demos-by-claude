package org.learningfromexperience.shopflow.orders;

import org.learningfromexperience.shopflow.loyalty.LoyaltyPointsCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class OrderHistoryService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm").withZone(ZoneId.systemDefault());

    private final OrderRepository orderRepository;
    private final LoyaltyPointsCalculator loyaltyPointsCalculator;

    public OrderHistoryService(OrderRepository orderRepository, LoyaltyPointsCalculator loyaltyPointsCalculator) {
        this.orderRepository = orderRepository;
        this.loyaltyPointsCalculator = loyaltyPointsCalculator;
    }

    /**
     * My Orders shows a customer's 40 most recent orders, newest first.
     */
    @Transactional(readOnly = true)
    public List<OrderView> ordersOf(String customerId) {
        return orderRepository.findTop40ByCustomerIdOrderByCreatedAt(customerId).stream()
                .sorted(Comparator.comparing(CustomerOrder::getCreatedAt).reversed())
                .map(this::toView)
                .toList();
    }

    private OrderView toView(CustomerOrder order) {
        List<OrderLineView> lines = order.getLines().stream()
                .map(line -> new OrderLineView(
                        line.getProduct().getId(),
                        line.getProduct().getName(),
                        line.getProduct().getImage(),
                        line.getQuantity(),
                        line.getLineTotal()))
                .toList();
        return new OrderView(order.getId(), DATE_FORMAT.format(order.getCreatedAt()),
                order.getStatus().name(), order.getTotal(),
                loyaltyPointsCalculator.pointsFor(order.getTotal()), lines);
    }

    public record OrderView(Long id, String placedAt, String status, BigDecimal total, int loyaltyPoints,
                            List<OrderLineView> lines) {
    }

    public record OrderLineView(String productId, String productName, String image, int quantity, BigDecimal lineTotal) {
    }
}
