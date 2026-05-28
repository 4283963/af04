package com.warehouse.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StockMovementRequest {
    @NotNull(message = "库存ID不能为空")
    private Long inventoryId;

    private Long fromLocationId;

    @NotNull(message = "目标货位ID不能为空")
    private Long toLocationId;

    @NotNull(message = "转移数量不能为空")
    @Min(value = 1, message = "转移数量必须大于0")
    private Integer quantity;

    private String operatorName;

    private String remark;
}
