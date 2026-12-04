package org.learningfromexperience.shopflow.orders;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    List<CustomerOrder> findTop40ByCustomerIdOrderByCreatedAt(String customerId);
}
