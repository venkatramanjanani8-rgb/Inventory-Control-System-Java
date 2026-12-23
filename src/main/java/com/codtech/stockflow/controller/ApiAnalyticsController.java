package com.codtech.stockflow.controller;

import com.codtech.stockflow.model.Product;
import com.codtech.stockflow.service.DashboardService;
import com.codtech.stockflow.service.ProductService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiAnalyticsController {

    private final DashboardService dashboardService;
    private final ProductService productService;

    public ApiAnalyticsController(DashboardService dashboardService, ProductService productService) {
        this.dashboardService = dashboardService;
        this.productService = productService;
    }

    @GetMapping("/analytics")
    public Map<String, Object> getAnalytics() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("summary", dashboardService.buildSummaryMetrics());
        response.putAll(dashboardService.buildAnalyticsPayload());
        return response;
    }

    @GetMapping("/low-stock")
    public List<Map<String, Object>> getLowStockAlerts() {
        return productService.findAlertProducts().stream().map(this::toAlertSummary).toList();
    }

    private Map<String, Object> toAlertSummary(Product p) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", p.getId());
        item.put("name", p.getName());
        item.put("sku", p.getSku());
        item.put("quantity", p.getAvailableQuantity());
        item.put("minLevel", p.getMinimumStockLevel());
        item.put("status", p.getStockStatus().getLabel());
        return item;
    }
}
