package com.warehouse.controller;

import com.warehouse.dto.ApiResponse;
import com.warehouse.dto.StockMovementRequest;
import com.warehouse.entity.StockMovement;
import com.warehouse.service.StockMovementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movements")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StockMovementController {

    private final StockMovementService stockMovementService;

    @PostMapping
    public ApiResponse<StockMovement> createMovement(@Valid @RequestBody StockMovementRequest request) {
        try {
            StockMovement movement = stockMovementService.createMovement(request);
            return ApiResponse.success("创建转移成功", movement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/start")
    public ApiResponse<StockMovement> startMovement(@PathVariable Long id) {
        try {
            StockMovement movement = stockMovementService.startMovement(id);
            return ApiResponse.success("开始转移", movement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<StockMovement> completeMovement(@PathVariable Long id) {
        try {
            StockMovement movement = stockMovementService.completeMovement(id);
            return ApiResponse.success("转移完成", movement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping
    public ApiResponse<List<StockMovement>> getAllMovements() {
        return ApiResponse.success(stockMovementService.getAllMovements());
    }

    @GetMapping("/pending")
    public ApiResponse<List<StockMovement>> getPendingMovements() {
        return ApiResponse.success(stockMovementService.getPendingMovements());
    }

    @GetMapping("/in-progress")
    public ApiResponse<List<StockMovement>> getInProgressMovements() {
        return ApiResponse.success(stockMovementService.getInProgressMovements());
    }
}
