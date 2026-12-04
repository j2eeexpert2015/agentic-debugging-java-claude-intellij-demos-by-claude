package org.learningfromexperience.shopflow.invoices;

import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.learningfromexperience.shopflow.orders.OrderRepository;
import org.learningfromexperience.shopflow.web.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvoiceService {

    private final OrderRepository orderRepository;

    public InvoiceService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public CustomerOrder orderForInvoice(Long orderId) {
        return orderRepository.findForInvoice(orderId)
                .orElseThrow(() -> new NotFoundException("Unknown order " + orderId));
    }
}
