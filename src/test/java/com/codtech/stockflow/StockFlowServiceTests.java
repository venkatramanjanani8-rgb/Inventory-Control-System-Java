package com.codtech.stockflow;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.model.Category;
import com.codtech.stockflow.model.MovementType;
import com.codtech.stockflow.model.Product;
import com.codtech.stockflow.model.StockStatus;
import com.codtech.stockflow.service.CategoryService;
import com.codtech.stockflow.service.ProductService;
import com.codtech.stockflow.service.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class StockFlowServiceTests {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private StockService stockService;

    @Test
    void preventsDuplicateSkuAndComputesStockStatus() {
        Category cat = categoryService.save(new Category("Test Hardware", "Temporary test category", "#7655E9"));

        Product p = new Product();
        p.setName("Torque Wrench");
        p.setSku("TST-9001");
        p.setSupplierName("Precision Co.");
        p.setPurchasePrice(new BigDecimal("25.00"));
        p.setSellingPrice(new BigDecimal("49.00"));
        p.setAvailableQuantity(4);
        p.setMinimumStockLevel(5);

        Product saved = productService.save(p, cat.getId());
        assertEquals(StockStatus.LOW_STOCK, saved.getStockStatus());

        Product dup = new Product();
        dup.setName("Duplicate Item");
        dup.setSku("tst-9001");
        dup.setSupplierName("Other Co.");
        dup.setPurchasePrice(new BigDecimal("10.00"));
        dup.setSellingPrice(new BigDecimal("15.00"));
        dup.setAvailableQuantity(10);
        dup.setMinimumStockLevel(2);

        assertThrows(BusinessValidationException.class, () -> productService.save(dup, cat.getId()));
    }

    @Test
    void preventsNegativeStockOnStockOut() {
        Category cat = categoryService.save(new Category("Test Optics", "Temporary test category", "#25C6B7"));

        Product p = new Product();
        p.setName("Rangefinder");
        p.setSku("TST-9002");
        p.setSupplierName("OptiLab");
        p.setPurchasePrice(new BigDecimal("90.00"));
        p.setSellingPrice(new BigDecimal("140.00"));
        p.setAvailableQuantity(5);
        p.setMinimumStockLevel(2);

        Product saved = productService.save(p, cat.getId());

        assertThrows(BusinessValidationException.class,
                () -> stockService.recordMovement(saved.getId(), MovementType.STOCK_OUT, 6, "Over-withdraw test"));

        stockService.recordMovement(saved.getId(), MovementType.STOCK_IN, 10, "Restock shipment");
        assertEquals(15, productService.findById(saved.getId()).getAvailableQuantity());

        stockService.recordMovement(saved.getId(), MovementType.STOCK_OUT, 15, "Full dispatch");
        assertEquals(StockStatus.OUT_OF_STOCK, productService.findById(saved.getId()).getStockStatus());
    }
}
