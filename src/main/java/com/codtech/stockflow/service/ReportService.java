package com.codtech.stockflow.service;

import com.codtech.stockflow.model.Category;
import com.codtech.stockflow.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ReportService {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ReportService(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    public List<Map<String, Object>> buildCategorySummary() {
        List<Category> categories = categoryService.findAll();
        List<Product> products = productService.findAll();
        List<Map<String, Object>> rows = new ArrayList<>();

        for (Category category : categories) {
            int productCount = 0;
            int totalUnits = 0;
            BigDecimal totalValue = BigDecimal.ZERO;
            BigDecimal retailValue = BigDecimal.ZERO;

            for (Product p : products) {
                if (p.getCategory() != null && Objects.equals(p.getCategory().getId(), category.getId())) {
                    productCount++;
                    totalUnits += p.getAvailableQuantity();
                    totalValue = totalValue.add(p.getInventoryValue());
                    retailValue = retailValue.add(p.getRetailValue());
                }
            }

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", category.getName());
            row.put("color", category.getAccentColor());
            row.put("productCount", productCount);
            row.put("totalUnits", totalUnits);
            row.put("inventoryValue", totalValue);
            row.put("retailValue", retailValue);
            rows.add(row);
        }
        return rows;
    }

    public String generateInventoryCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID,Name,SKU,Category,Supplier,Purchase Price,Selling Price,Available Quantity,Min Stock Level,Stock Status,Inventory Value,Date Added\n");
        for (Product p : productService.findAll()) {
            sb.append(p.getId()).append(',')
                    .append(escapeCsv(p.getName())).append(',')
                    .append(escapeCsv(p.getSku())).append(',')
                    .append(escapeCsv(p.getCategory().getName())).append(',')
                    .append(escapeCsv(p.getSupplierName())).append(',')
                    .append(p.getPurchasePrice()).append(',')
                    .append(p.getSellingPrice()).append(',')
                    .append(p.getAvailableQuantity()).append(',')
                    .append(p.getMinimumStockLevel()).append(',')
                    .append(escapeCsv(p.getStockStatus().getLabel())).append(',')
                    .append(p.getInventoryValue()).append(',')
                    .append(p.getDateAdded()).append('\n');
        }
        return sb.toString();
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
