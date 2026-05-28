package com.warehouse.service;

import com.warehouse.entity.Inventory;
import com.warehouse.entity.ShelfLocation;
import com.warehouse.repository.InventoryRepository;
import com.warehouse.repository.ShelfLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ShelfLocationRepository shelfLocationRepository;

    @Transactional(readOnly = true)
    public List<Inventory> getAllInventory() {
        List<Inventory> inventories = inventoryRepository.findAll();
        inventories.forEach(this::populateLocationCode);
        return inventories;
    }

    @Transactional(readOnly = true)
    public Optional<Inventory> getInventoryById(Long id) {
        return inventoryRepository.findById(id).map(inv -> {
            populateLocationCode(inv);
            return inv;
        });
    }

    @Transactional(readOnly = true)
    public Optional<Inventory> getInventoryBySku(String sku) {
        return inventoryRepository.findBySku(sku).map(inv -> {
            populateLocationCode(inv);
            return inv;
        });
    }

    @Transactional
    public Inventory saveInventory(Inventory inventory) {
        return inventoryRepository.save(inventory);
    }

    @Transactional
    public void deleteInventory(Long id) {
        inventoryRepository.deleteById(id);
    }

    private void populateLocationCode(Inventory inventory) {
        if (inventory.getShelfLocation() != null) {
            inventory.setShelfLocationCode(inventory.getShelfLocation().getCode());
        }
    }
}
