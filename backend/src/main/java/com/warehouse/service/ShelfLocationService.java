package com.warehouse.service;

import com.warehouse.entity.ShelfLocation;
import com.warehouse.repository.ShelfLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShelfLocationService {

    private final ShelfLocationRepository shelfLocationRepository;

    public List<ShelfLocation> getAllLocations() {
        return shelfLocationRepository.findAll();
    }

    public Optional<ShelfLocation> getLocationById(Long id) {
        return shelfLocationRepository.findById(id);
    }

    public Optional<ShelfLocation> getLocationByCode(String code) {
        return shelfLocationRepository.findByCode(code);
    }

    public List<ShelfLocation> getLocationsByZone(String zone) {
        return shelfLocationRepository.findByZone(zone);
    }

    public List<ShelfLocation> getAvailableLocations() {
        return shelfLocationRepository.findByIsOccupiedFalse();
    }

    public ShelfLocation saveLocation(ShelfLocation location) {
        return shelfLocationRepository.save(location);
    }

    public void deleteLocation(Long id) {
        shelfLocationRepository.deleteById(id);
    }
}
