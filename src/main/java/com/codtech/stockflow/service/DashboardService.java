package com.codtech.stockflow.service;

import com.codtech.stockflow.model.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final StockService stockService;

    public DashboardService(ProductService productService,
                            CategoryService categoryService,
                            StockService stockService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.stockService = stockService;
    }

    public Map<String, Object> buildSummaryMetrics() {
        List<Product> products = productService.findAll();
        int totalProducts = products.size();
        int totalUnits = products.stream().mapToInt(Product::getAvailableQuantity).sum();
        long lowStockCount = products.stream().filter(p -> p.getStockStatus() == StockStatus.LOW_STOCK).count();
        long outOfStockCount = products.stream().filter(p -> p.getStockStatus() == StockStatus.OUT_OF_STOCK).count();
        BigDecimal totalInventoryValue = products.stream()
                .map(Product::getInventoryValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("totalProducts", totalProducts);
        metrics.put("totalUnits", totalUnits);
        metrics.put("lowStockCount", lowStockCount);
        metrics.put("outOfStockCount", outOfStockCount);
        metrics.put("totalInventoryValue", totalInventoryValue);
        metrics.put("alertCount", lowStockCount + outOfStockCount);
        return metrics;
    }

    public Map<String, Object> buildAnalyticsPayload() {
        List<Product> products = productService.findAll();
        List<Category> categories = categoryService.findAll();
        List<StockMovement> movements = stockService.findAllMovements();

        // 1. Stock distribution & value by category
        List<String> categoryLabels = new ArrayList<>();
        List<Integer> categoryUnits = new ArrayList<>();
        List<BigDecimal> categoryValues = new ArrayList<>();
        List<String> categoryColors = new ArrayList<>();

        for (Category category : categories) {
            int units = 0;
            BigDecimal value = BigDecimal.ZERO;
            for (Product p : products) {
                if (p.getCategory() != null && Objects.equals(p.getCategory().getId(), category.getId())) {
                    units += p.getAvailableQuantity();
                    value = value.add(p.getInventoryValue());
                }
            }
            if (units > 0 || value.compareTo(BigDecimal.ZERO) > 0) {
                categoryLabels.add(category.getName());
                categoryUnits.add(units);
                categoryValues.add(value);
                categoryColors.add(category.getAccentColor());
            }
        }

        // 2. Low-stock & status overview
        long inStockCount = products.stream().filter(p -> p.getStockStatus() == StockStatus.IN_STOCK).count();
        long lowStockCount = products.stream().filter(p -> p.getStockStatus() == StockStatus.LOW_STOCK).count();
        long outOfStockCount = products.stream().filter(p -> p.getStockStatus() == StockStatus.OUT_OF_STOCK).count();

        // 3. Monthly stock movement (last 6 months)
        DateTimeFormatter monthLabelFmt = DateTimeFormatter.ofPattern("MMM");
        List<String> monthLabels = new ArrayList<>();
        List<Integer> stockInByMonth = new ArrayList<>();
        List<Integer> stockOutByMonth = new ArrayList<>();

        YearMonth currentMonth = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth ym = currentMonth.minusMonths(i);
            monthLabels.add(ym.format(monthLabelFmt));
            int inTotal = 0;
            int outTotal = 0;
            for (StockMovement m : movements) {
                if (m.getMovedAt() != null && YearMonth.from(m.getMovedAt()).equals(ym)) {
                    if (m.getMovementType() == MovementType.STOCK_IN) {
                        inTotal += m.getQuantity();
                    } else if (m.getMovementType() == MovementType.STOCK_OUT) {
                        outTotal += m.getQuantity();
                    }
                }
            }
            stockInByMonth.add(inTotal);
            stockOutByMonth.add(outTotal);
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("categoryLabels", categoryLabels);
        payload.put("categoryUnits", categoryUnits);
        payload.put("categoryValues", categoryValues);
        payload.put("categoryColors", categoryColors);
        payload.put("statusCounts", List.of(inStockCount, lowStockCount, outOfStockCount));
        payload.put("monthLabels", monthLabels);
        payload.put("stockInByMonth", stockInByMonth);
        payload.put("stockOutByMonth", stockOutByMonth);
        return payload;
    }
}
