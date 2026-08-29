package com.eshoppingzone.order.repository;

import com.eshoppingzone.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByOrderDateDesc(Long customerId);
    List<Order> findByDeliveryAgentIdOrderByOrderDateDesc(Long deliveryAgentId);
    List<Order> findAllByOrderByOrderDateDesc();
}
