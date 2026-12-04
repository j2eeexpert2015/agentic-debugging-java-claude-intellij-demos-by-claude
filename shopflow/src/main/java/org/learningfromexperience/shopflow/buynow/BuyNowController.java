package org.learningfromexperience.shopflow.buynow;

import org.learningfromexperience.shopflow.checkout.CheckoutController.OrderPlaced;
import org.learningfromexperience.shopflow.orders.CustomerOrder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BuyNowController {

    private final BuyNowService buyNowService;

    public BuyNowController(BuyNowService buyNowService) {
        this.buyNowService = buyNowService;
    }

    @PostMapping("/api/orders/buy-now")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderPlaced buyNow(@RequestBody BuyNowRequest request) {
        CustomerOrder order = buyNowService.buyNow(request);
        return new OrderPlaced(order.getId(), order.getStatus().name(), order.getTotal());
    }
}
