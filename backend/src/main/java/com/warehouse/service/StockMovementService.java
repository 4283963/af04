package com.warehouse.service;

import com.warehouse.dto.StockMovementRequest;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.ShelfLocation;
import com.warehouse.entity.StockMovement;
import com.warehouse.repository.InventoryRepository;
import com.warehouse.repository.ShelfLocationRepository;
import com.warehouse.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository stockMovementRepository;
    private final InventoryRepository inventoryRepository;
    private final ShelfLocationRepository shelfLocationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public StockMovement createMovement(StockMovementRequest request) {
        Inventory inventory = inventoryRepository.findById(request.getInventoryId())
                .orElseThrow(() -> new RuntimeException("库存不存在"));

        if (inventory.getQuantity() < request.getQuantity()) {
            throw new RuntimeException("库存数量不足");
        }

        ShelfLocation toLocation = shelfLocationRepository.findById(request.getToLocationId())
                .orElseThrow(() -> new RuntimeException("目标货位不存在"));

        if (toLocation.getCurrentCapacity() + request.getQuantity() > toLocation.getMaxCapacity()) {
            throw new RuntimeException("目标货位容量不足");
        }

        ShelfLocation fromLocation = null;
        if (request.getFromLocationId() != null) {
            fromLocation = shelfLocationRepository.findById(request.getFromLocationId())
                    .orElseThrow(() -> new RuntimeException("源货位不存在"));
        }

        StockMovement movement = new StockMovement();
        movement.setInventory(inventory);
        movement.setSku(inventory.getSku());
        movement.setFromLocation(fromLocation);
        movement.setFromLocationCode(fromLocation != null ? fromLocation.getCode() : null);
        movement.setToLocation(toLocation);
        movement.setToLocationCode(toLocation.getCode());
        movement.setQuantity(request.getQuantity());
        movement.setStatus(StockMovement.MovementStatus.PENDING);
        movement.setOperatorName(request.getOperatorName());
        movement.setRemark(request.getRemark());

        movement = stockMovementRepository.saveAndFlush(movement);

        notifyMovementUpdate(movement);

        return movement;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public StockMovement startMovement(Long movementId) {
        StockMovement movement = stockMovementRepository.findById(movementId)
                .orElseThrow(() -> new RuntimeException("转移记录不存在"));

        movement.setStatus(StockMovement.MovementStatus.IN_PROGRESS);
        movement = stockMovementRepository.saveAndFlush(movement);

        notifyMovementUpdate(movement);

        return movement;
    }

    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public StockMovement completeMovement(Long movementId) {
        StockMovement movement = stockMovementRepository.findById(movementId)
                .orElseThrow(() -> new RuntimeException("转移记录不存在"));

        Inventory inventory = movement.getInventory();
        if (inventory == null) {
            throw new RuntimeException("关联库存不存在");
        }

        ShelfLocation toLocation = movement.getToLocation();
        if (toLocation == null) {
            throw new RuntimeException("目标货位不存在");
        }

        ShelfLocation fromLocation = movement.getFromLocation();
        if (fromLocation != null) {
            int newCapacity = fromLocation.getCurrentCapacity() - movement.getQuantity();
            if (newCapacity < 0) {
                throw new RuntimeException("源货位容量不足，无法完成转移");
            }
            
            fromLocation.setCurrentCapacity(newCapacity);
            if (newCapacity <= 0) {
                fromLocation.setIsOccupied(false);
                fromLocation.setCategory(null);
            }
            shelfLocationRepository.saveAndFlush(fromLocation);
        }

        inventory.setShelfLocation(toLocation);
        inventoryRepository.saveAndFlush(inventory);

        toLocation.setCurrentCapacity(toLocation.getCurrentCapacity() + movement.getQuantity());
        toLocation.setIsOccupied(true);
        toLocation.setCategory(inventory.getCategory());
        shelfLocationRepository.saveAndFlush(toLocation);

        movement.setStatus(StockMovement.MovementStatus.COMPLETED);
        movement = stockMovementRepository.saveAndFlush(movement);

        notifyMovementUpdate(movement);
        notifyLocationUpdate();

        return movement;
    }

    @Transactional(readOnly = true)
    public List<StockMovement> getAllMovements() {
        return stockMovementRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<StockMovement> getPendingMovements() {
        return stockMovementRepository.findByStatus(StockMovement.MovementStatus.PENDING);
    }

    @Transactional(readOnly = true)
    public List<StockMovement> getInProgressMovements() {
        return stockMovementRepository.findByStatus(StockMovement.MovementStatus.IN_PROGRESS);
    }

    private void notifyMovementUpdate(StockMovement movement) {
        messagingTemplate.convertAndSend("/topic/movements", movement);
    }

    private void notifyLocationUpdate() {
        List<ShelfLocation> locations = shelfLocationRepository.findAll();
        messagingTemplate.convertAndSend("/topic/locations", locations);
    }
}
