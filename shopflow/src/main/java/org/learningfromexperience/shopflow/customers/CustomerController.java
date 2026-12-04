package org.learningfromexperience.shopflow.customers;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<CustomerView> customers() {
        return customerRepository.findAllByOrderByIdAsc().stream()
                .map(c -> new CustomerView(c.getId(), c.getName(), c.getEmail()))
                .toList();
    }

    public record CustomerView(String id, String name, String email) {
    }
}
