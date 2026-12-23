package com.codtech.stockflow.controller;

import com.codtech.stockflow.service.DashboardService;
import com.codtech.stockflow.service.ProductService;
import com.codtech.stockflow.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final ProductService productService;
    private final StockService stockService;

    public DashboardController(DashboardService dashboardService,
                               ProductService productService,
                               StockService stockService) {
        this.dashboardService = dashboardService;
        this.productService = productService;
        this.stockService = stockService;
    }

    @GetMapping("/")
    public String overview(Model model) {
        Map<String, Object> summary = dashboardService.buildSummaryMetrics();
        model.addAttribute("activePage", "overview");
        model.addAttribute("summary", summary);
        model.addAttribute("recentProducts", productService.findRecentlyAdded());
        model.addAttribute("alertProducts", productService.findAlertProducts());
        model.addAttribute("recentMovements", stockService.findRecentMovements());
        return "overview";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        model.addAttribute("activePage", "alerts");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("lowStockProducts", productService.findLowStockProducts());
        model.addAttribute("outOfStockProducts", productService.findOutOfStockProducts());
        return "alerts";
    }
}
