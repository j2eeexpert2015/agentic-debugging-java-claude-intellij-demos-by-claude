package org.learningfromexperience.shopflow.orders;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {

    @Query("select o.id from CustomerOrder o where o.customer.id = :customerId order by o.createdAt desc")
    List<Long> findRecentOrderIds(@Param("customerId") String customerId, Limit limit);

    @EntityGraph(attributePaths = {"lines", "lines.product"})
    List<CustomerOrder> findByIdIn(Collection<Long> ids);

    @Query("""
            select o from CustomerOrder o
              join fetch o.customer
              join fetch o.lines l
              join fetch l.product
            where o.id = :id""")
    Optional<CustomerOrder> findForInvoice(@Param("id") Long id);
}
