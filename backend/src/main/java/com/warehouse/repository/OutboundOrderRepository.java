package com.warehouse.repository;

import com.warehouse.entity.OutboundOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OutboundOrderRepository extends JpaRepository<OutboundOrder, Long> {

    @Query("SELECT o.sku, COUNT(o) as orderCount, SUM(o.quantity) as totalQuantity " +
           "FROM OutboundOrder o " +
           "WHERE o.createdAt >= :startDate " +
           "GROUP BY o.sku " +
           "ORDER BY orderCount DESC, totalQuantity DESC")
    List<Object[]> findHotSkusInPeriod(@Param("startDate") LocalDateTime startDate);

    @Query("SELECT DISTINCT o.sku FROM OutboundOrder o WHERE o.createdAt >= :startDate")
    List<String> findSkusInPeriod(@Param("startDate") LocalDateTime startDate);
}
