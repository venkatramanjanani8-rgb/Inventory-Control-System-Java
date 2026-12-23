package com.codtech.stockflow.controller;

import com.codtech.stockflow.service.DashboardService;
import com.codtech.stockflow.service.ProductService;
import com.codtech.stockflow.service.ReportService;
import com.codtech.stockflow.service.StockService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final DashboardService dashboardService;
    private final ProductService productService;
    private final StockService stockService;

    public ReportController(ReportService reportService,
                            DashboardService dashboardService,
                            ProductService productService,
                            StockService stockService) {
        this.reportService = reportService;
        this.dashboardService = dashboardService;
        this.productService = productService;
        this.stockService = stockService;
    }

    @GetMapping
    public String reportsPage(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                              Model model) {
        model.addAttribute("activePage", "reports");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("categorySummary", reportService.buildCategorySummary());
        model.addAttribute("lowStockProducts", productService.findLowStockProducts());
        model.addAttribute("outOfStockProducts", productService.findOutOfStockProducts());
        model.addAttribute("movements", stockService.filterByDateRange(fromDate, toDate));
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        return "reports";
    }

    @GetMapping("/export-csv")
    public ResponseEntity<byte[]> exportCsv() {
        String csv = reportService.generateInventoryCsv();
        byte[] bytes = csv.getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=stockflow-inventory-report.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(bytes);
    }
}
