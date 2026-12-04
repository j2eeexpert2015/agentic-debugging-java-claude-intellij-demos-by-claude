package org.learningfromexperience.shopflow.catalog;

import org.learningfromexperience.shopflow.pricing.PriceKey;
import org.learningfromexperience.shopflow.pricing.PricingService;
import org.learningfromexperience.shopflow.pricing.Region;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class CatalogController {

    private final ProductRepository productRepository;
    private final PricingService pricingService;

    public CatalogController(ProductRepository productRepository, PricingService pricingService) {
        this.productRepository = productRepository;
        this.pricingService = pricingService;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<ProductView> products(@RequestParam(name = "region", required = false) String region) {
        Region deliveryRegion = Region.fromNullable(region);
        return productRepository.findAllByOrderByNameAsc().stream()
                .map(p -> new ProductView(p.getId(), p.getName(), p.getDescription(),
                        pricingService.priceFor(new PriceKey(p.getId(), deliveryRegion)),
                        p.getStock(), p.getImage()))
                .toList();
    }

    public record ProductView(String id, String name, String description, BigDecimal price, int stock, String image) {
    }
}
