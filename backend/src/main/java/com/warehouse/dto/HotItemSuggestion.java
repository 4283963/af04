package com.warehouse.dto;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class HotItemSuggestion {
    private Long inventoryId;
    private String sku;
    private String name;
    private String category;
    private Integer outboundCount;
    private Integer totalOutboundQuantity;
    private String currentLocationCode;
    private String suggestedLocationCode;
    private String reason;
}
