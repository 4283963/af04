package com.warehouse.repository;

import com.warehouse.entity.ShelfLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShelfLocationRepository extends JpaRepository<ShelfLocation, Long> {
    Optional<ShelfLocation> findByCode(String code);
    List<ShelfLocation> findByZone(String zone);
    List<ShelfLocation> findByIsOccupiedFalse();
    List<ShelfLocation> findByCategory(String category);
}
