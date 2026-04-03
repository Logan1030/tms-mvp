package com.tms.repository;

import com.tms.entity.OrderException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderExceptionRepository extends JpaRepository<OrderException, Long> {
    List<OrderException> findByOrderId(Long orderId);
    List<OrderException> findByStatus(String status);
}
