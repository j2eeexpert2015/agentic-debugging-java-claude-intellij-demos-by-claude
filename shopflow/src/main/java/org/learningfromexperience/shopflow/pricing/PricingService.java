package org.learningfromexperience.shopflow.pricing;

import org.learningfromexperience.shopflow.catalog.Product;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.web.NotFoundException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class PricingService {

    public static final String PRICE_CACHE = "regional-prices";

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final ProductRepository productRepository;

    public PricingService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Cacheable(PRICE_CACHE)
    @Transactional(readOnly = true)
    public BigDecimal priceFor(PriceKey key) {
        Product product = productRepository.findById(key.getProductId())
                .orElseThrow(() -> new NotFoundException("Unknown product " + key.getProductId()));
        BigDecimal surcharge = product.getPrice()
                .multiply(key.getRegion().getSurchargePercent())
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
        return product.getPrice().add(surcharge).setScale(0, RoundingMode.HALF_UP).setScale(2);
    }
}
