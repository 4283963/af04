package com.warehouse.service;

import com.warehouse.dto.HotItemSuggestion;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.ShelfLocation;
import com.warehouse.repository.InventoryRepository;
import com.warehouse.repository.OutboundOrderRepository;
import com.warehouse.repository.ShelfLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotItemAnalysisService {

    private final OutboundOrderRepository outboundOrderRepository;
    private final InventoryRepository inventoryRepository;
    private final ShelfLocationRepository shelfLocationRepository;

    private static final int HOT_THRESHOLD = 3;
    private static final String FRONT_ZONE = "A";
    private static final int FRONT_ROW = 1;

    @Transactional(readOnly = true)
    public List<HotItemSuggestion> analyzeHotItems() {
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);
        
        List<Object[]> hotSkuStats = outboundOrderRepository.findHotSkusInPeriod(oneMonthAgo);
        
        if (hotSkuStats.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> hotSkus = hotSkuStats.stream()
                .filter(row -> {
                    Long orderCount = (Long) row[1];
                    return orderCount >= HOT_THRESHOLD;
                })
                .map(row -> (String) row[0])
                .collect(Collectors.toList());

        if (hotSkus.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Integer> outboundCountMap = hotSkuStats.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Long) row[1]).intValue()
                ));

        Map<String, Integer> totalQuantityMap = hotSkuStats.stream()
                .collect(Collectors.toMap(
                        row -> (String) row[0],
                        row -> ((Long) row[2]).intValue()
                ));

        List<Inventory> hotInventories = inventoryRepository.findAll().stream()
                .filter(inv -> hotSkus.contains(inv.getSku()))
                .collect(Collectors.toList());

        List<ShelfLocation> frontRowLocations = shelfLocationRepository.findByZone(FRONT_ZONE).stream()
                .filter(loc -> loc.getRowNum() == FRONT_ROW)
                .collect(Collectors.toList());

        List<HotItemSuggestion> suggestions = new ArrayList<>();

        for (Inventory inventory : hotInventories) {
            String currentLocationCode = null;
            boolean isInFrontRow = false;

            if (inventory.getShelfLocation() != null) {
                currentLocationCode = inventory.getShelfLocation().getCode();
                isInFrontRow = inventory.getShelfLocation().getZone().equals(FRONT_ZONE)
                        && inventory.getShelfLocation().getRowNum() == FRONT_ROW;
            }

            if (!isInFrontRow) {
                ShelfLocation suggestedLocation = findBestFrontLocation(frontRowLocations, inventory);
                
                if (suggestedLocation != null) {
                    String reason = generateReason(
                            inventory,
                            outboundCountMap.getOrDefault(inventory.getSku(), 0),
                            totalQuantityMap.getOrDefault(inventory.getSku(), 0)
                    );

                    suggestions.add(new HotItemSuggestion(
                            inventory.getId(),
                            inventory.getSku(),
                            inventory.getName(),
                            inventory.getCategory(),
                            outboundCountMap.getOrDefault(inventory.getSku(), 0),
                            totalQuantityMap.getOrDefault(inventory.getSku(), 0),
                            currentLocationCode != null ? currentLocationCode : "待上架",
                            suggestedLocation.getCode(),
                            reason
                    ));
                }
            }
        }

        return suggestions;
    }

    private ShelfLocation findBestFrontLocation(List<ShelfLocation> frontRowLocations, Inventory inventory) {
        return frontRowLocations.stream()
                .filter(loc -> loc.getCurrentCapacity() + inventory.getQuantity() <= loc.getMaxCapacity())
                .min((a, b) -> {
                    int capCompare = Integer.compare(b.getCurrentCapacity(), a.getCurrentCapacity());
                    if (capCompare != 0) return capCompare;
                    return Integer.compare(a.getLevel(), b.getLevel());
                })
                .orElse(frontRowLocations.stream()
                        .filter(loc -> loc.getCurrentCapacity() < loc.getMaxCapacity())
                        .findFirst()
                        .orElse(null));
    }

    private String generateReason(Inventory inventory, int outboundCount, int totalQuantity) {
        StringBuilder reason = new StringBuilder();
        reason.append("该配件近1个月出库").append(outboundCount).append("次");
        reason.append("，累计").append(totalQuantity).append(inventory.getUnit() != null ? inventory.getUnit() : "件");
        
        if (outboundCount >= 10) {
            reason.append("，属于热销爆款");
        } else if (outboundCount >= 5) {
            reason.append("，出库频率较高");
        } else {
            reason.append("，建议优化货位");
        }
        
        reason.append("，建议移至门口A区1排货架方便出货");
        return reason.toString();
    }
}
