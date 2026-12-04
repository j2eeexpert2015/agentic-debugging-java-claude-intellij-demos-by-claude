package org.learningfromexperience.shopflow;

import org.junit.jupiter.api.Test;
import org.learningfromexperience.shopflow.catalog.ProductRepository;
import org.learningfromexperience.shopflow.customers.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class ShopFlowApplicationTests {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void startsWithTheDemoData() {
        assertEquals(8, productRepository.count());
        assertEquals(2, customerRepository.count());
    }
}
