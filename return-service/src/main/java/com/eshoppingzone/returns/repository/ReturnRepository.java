package com.eshoppingzone.returns.repository;

import com.eshoppingzone.returns.entity.ReturnRequest;
import com.eshoppingzone.returns.entity.ReturnStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReturnRepository extends JpaRepository<ReturnRequest, Long> {
    List<ReturnRequest> findByCustomerIdOrderByRequestedAtDesc(Long customerId);
    List<ReturnRequest> findByStatusOrderByRequestedAtDesc(ReturnStatus status);
    Optional<ReturnRequest> findByOrderId(Long orderId);
    boolean existsByOrderId(Long orderId);
}
