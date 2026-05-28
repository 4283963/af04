package com.warehouse.controller;

import com.warehouse.dto.ApiResponse;
import com.warehouse.entity.ShelfLocation;
import com.warehouse.service.ShelfLocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ShelfLocationController {

    private final ShelfLocationService shelfLocationService;

    @GetMapping
    public ApiResponse<List<ShelfLocation>> getAllLocations() {
        return ApiResponse.success(shelfLocationService.getAllLocations());
    }

    @GetMapping("/{id}")
    public ApiResponse<ShelfLocation> getLocationById(@PathVariable Long id) {
        return shelfLocationService.getLocationById(id)
                .map(ApiResponse::success)
                .orElse(ApiResponse.error("货位不存在"));
    }

    @GetMapping("/code/{code}")
    public ApiResponse<ShelfLocation> getLocationByCode(@PathVariable String code) {
        return shelfLocationService.getLocationByCode(code)
                .map(ApiResponse::success)
                .orElse(ApiResponse.error("货位不存在"));
    }

    @GetMapping("/zone/{zone}")
    public ApiResponse<List<ShelfLocation>> getLocationsByZone(@PathVariable String zone) {
        return ApiResponse.success(shelfLocationService.getLocationsByZone(zone));
    }

    @GetMapping("/available")
    public ApiResponse<List<ShelfLocation>> getAvailableLocations() {
        return ApiResponse.success(shelfLocationService.getAvailableLocations());
    }

    @PostMapping
    public ApiResponse<ShelfLocation> createLocation(@RequestBody ShelfLocation location) {
        return ApiResponse.success("创建成功", shelfLocationService.saveLocation(location));
    }

    @PutMapping("/{id}")
    public ApiResponse<ShelfLocation> updateLocation(@PathVariable Long id, @RequestBody ShelfLocation location) {
        location.setId(id);
        return ApiResponse.success("更新成功", shelfLocationService.saveLocation(location));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteLocation(@PathVariable Long id) {
        shelfLocationService.deleteLocation(id);
        return ApiResponse.success("删除成功", null);
    }
}
