package com.tms.repository;

import com.tms.entity.Tracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrackingRepository extends JpaRepository<Tracking, Long> {
    
    List<Tracking> findByOrderIdOrderByOperateTimeDesc(Long orderId);
    
    List<Tracking> findByOrderId(Long orderId);
}
