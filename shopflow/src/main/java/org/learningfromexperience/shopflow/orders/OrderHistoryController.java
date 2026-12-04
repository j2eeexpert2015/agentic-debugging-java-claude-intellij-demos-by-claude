package org.learningfromexperience.shopflow.orders;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class OrderHistoryController {

    private final OrderHistoryService orderHistoryService;

    public OrderHistoryController(OrderHistoryService orderHistoryService) {
        this.orderHistoryService = orderHistoryService;
    }

    @GetMapping("/api/customers/{customerId}/orders")
    public List<OrderHistoryService.OrderView> orders(@PathVariable("customerId") String customerId) {
        return orderHistoryService.ordersOf(customerId);
    }
}
