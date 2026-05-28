package com.warehouse.controller;

import com.warehouse.dto.ApiResponse;
import com.warehouse.entity.Inventory;
import com.warehouse.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ApiResponse<List<Inventory>> getAllInventory() {
        return ApiResponse.success(inventoryService.getAllInventory());
    }

    @GetMapping("/{id}")
    public ApiResponse<Inventory> getInventoryById(@PathVariable Long id) {
        return inventoryService.getInventoryById(id)
                .map(ApiResponse::success)
                .orElse(ApiResponse.error("库存不存在"));
    }

    @GetMapping("/sku/{sku}")
    public ApiResponse<Inventory> getInventoryBySku(@PathVariable String sku) {
        return inventoryService.getInventoryBySku(sku)
                .map(ApiResponse::success)
                .orElse(ApiResponse.error("库存不存在"));
    }

    @PostMapping
    public ApiResponse<Inventory> createInventory(@RequestBody Inventory inventory) {
        return ApiResponse.success("创建成功", inventoryService.saveInventory(inventory));
    }

    @PutMapping("/{id}")
    public ApiResponse<Inventory> updateInventory(@PathVariable Long id, @RequestBody Inventory inventory) {
        inventory.setId(id);
        return ApiResponse.success("更新成功", inventoryService.saveInventory(inventory));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteInventory(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return ApiResponse.success("删除成功", null);
    }
}
