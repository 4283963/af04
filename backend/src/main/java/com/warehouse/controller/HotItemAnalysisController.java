package com.warehouse.controller;

import com.warehouse.dto.ApiResponse;
import com.warehouse.dto.HotItemSuggestion;
import com.warehouse.service.HotItemAnalysisService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hot-items")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class HotItemAnalysisController {

    private final HotItemAnalysisService hotItemAnalysisService;

    @GetMapping("/suggestions")
    public ApiResponse<List<HotItemSuggestion>> getHotItemSuggestions() {
        try {
            List<HotItemSuggestion> suggestions = hotItemAnalysisService.analyzeHotItems();
            return ApiResponse.success(suggestions);
        } catch (Exception e) {
            return ApiResponse.error("分析热销商品分析失败: " + e.getMessage());
        }
    }
}
