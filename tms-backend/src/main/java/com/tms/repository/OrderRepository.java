package com.tms.repository;

import com.tms.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    Page<Order> findByStatus(String status, Pageable pageable);
    
    Optional<Order> findByOrderNo(String orderNo);
    
    @Query("SELECT COALESCE(MAX(CAST(SUBSTRING(o.orderNo, 11), int)), 0) FROM Order o WHERE o.orderNo LIKE :prefix%")
    Long findMaxSequenceByDatePrefix(@Param("prefix") String prefix);
    
    @Query("SELECT o FROM Order o WHERE o.status IN :statuses")
    Page<Order> findByStatusIn(@Param("statuses") java.util.List<String> statuses, Pageable pageable);
}
