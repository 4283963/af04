package com.warehouse.repository;

import com.warehouse.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findByStatus(StockMovement.MovementStatus status);
    List<StockMovement> findBySku(String sku);
    List<StockMovement> findTop10ByOrderByCreatedAtDesc();
}
