package com.codtech.stockflow.config;

import com.codtech.stockflow.model.*;
import com.codtech.stockflow.repository.CategoryRepository;
import com.codtech.stockflow.repository.ProductRepository;
import com.codtech.stockflow.repository.StockMovementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    public DataInitializer(CategoryRepository categoryRepository,
                           ProductRepository productRepository,
                           StockMovementRepository stockMovementRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    @Override
    public void run(String... args) {
        Map<String, Category> categories = seedCategories();
        if (productRepository.count() == 0) {
            List<Product> seeded = seedProducts(categories);
            seedMovements(seeded);
        }
    }

    private Map<String, Category> seedCategories() {
        List<Category> defaults = List.of(
                new Category("Electronics", "Devices, peripherals, lighting, and tech accessories.", "#7655E9"),
                new Category("Clothing", "Everyday apparel, uniforms, and soft textiles.", "#FF7657"),
                new Category("Furniture", "Ergonomic office seating, desks, and storage units.", "#25C6B7"),
                new Category("Stationery", "Notebooks, paper supplies, and desk essentials.", "#FFD166"),
                new Category("Food & Beverages", "Pantry items, bottled drinks, and office snacks.", "#4385F5"),
                new Category("Accessories", "Bags, travel gear, bottles, and carry goods.", "#9B7EF2"),
                new Category("Other", "Miscellaneous supplies and uncategorized goods.", "#5C6482")
        );

        Map<String, Category> map = new LinkedHashMap<>();
        for (Category item : defaults) {
            Category existing = categoryRepository.findByNameIgnoreCase(item.getName())
                    .orElseGet(() -> categoryRepository.save(item));
            map.put(existing.getName(), existing);
        }
        return map;
    }

    private List<Product> seedProducts(Map<String, Category> cat) {
        LocalDate today = LocalDate.now();
        List<Product> products = List.of(
                buildProduct("Wireless Headphones", "ELC-1001", cat.get("Electronics"),
                        "Active noise-cancelling Bluetooth over-ear headphones.", "Nova Audio Labs",
                        "58.00", "99.99", 42, 10, today.minusDays(22)),
                buildProduct("Mechanical Keyboard", "ELC-1002", cat.get("Electronics"),
                        "Compact 75% tactile mechanical keyboard with RGB backlight.", "KeyCraft Supply",
                        "49.50", "89.00", 8, 12, today.minusDays(19)),
                buildProduct("Office Chair", "FRN-2001", cat.get("Furniture"),
                        "Breathable mesh ergonomic chair with lumbar support.", "Apex Seating Co.",
                        "135.00", "229.00", 16, 5, today.minusDays(16)),
                buildProduct("Notebook Set", "STN-3001", cat.get("Stationery"),
                        "Pack of 3 hardcover dot-grid A5 notebooks (160 pages).", "PaperMint Press",
                        "9.25", "19.50", 95, 25, today.minusDays(14)),
                buildProduct("Cotton T-Shirt", "CLT-4001", cat.get("Clothing"),
                        "100% combed organic cotton crewneck tee (Navy, M).", "LoomWorks Apparel",
                        "8.50", "22.00", 6, 15, today.minusDays(12)),
                buildProduct("Water Bottle", "ACC-5001", cat.get("Accessories"),
                        "Double-wall insulated stainless steel bottle (750 ml).", "HydroPeak Gear",
                        "11.00", "24.99", 54, 15, today.minusDays(11)),
                buildProduct("LED Desk Lamp", "ELC-1003", cat.get("Electronics"),
                        "Dimmable aluminum architect lamp with USB charging port.", "Lumina Studio",
                        "24.00", "49.00", 0, 8, today.minusDays(9)),
                buildProduct("Backpack", "ACC-5002", cat.get("Accessories"),
                        "Water-resistant 22L commuter pack with laptop sleeve.", "TrailLine Co.",
                        "29.00", "64.00", 28, 10, today.minusDays(8)),
                buildProduct("Printer Paper", "STN-3002", cat.get("Stationery"),
                        "500-sheet A4 bright white 80gsm copy paper ream.", "PaperMint Press",
                        "4.20", "8.99", 5, 20, today.minusDays(7)),
                buildProduct("Storage Cabinet", "FRN-2002", cat.get("Furniture"),
                        "Lockable steel 2-door office storage cabinet.", "Apex Seating Co.",
                        "160.00", "275.00", 0, 4, today.minusDays(5)),
                buildProduct("USB Flash Drive", "ELC-1004", cat.get("Electronics"),
                        "64GB USB 3.2 high-speed brushed metal flash drive.", "Nova Audio Labs",
                        "6.40", "14.99", 110, 30, today.minusDays(4)),
                buildProduct("Desk Organizer", "STN-3003", cat.get("Stationery"),
                        "Modular bamboo desktop caddy with phone stand.", "CraftDesk Goods",
                        "12.00", "26.50", 34, 10, today.minusDays(3)),
                buildProduct("Artisan Coffee Beans", "FDB-6001", cat.get("Food & Beverages"),
                        "Whole-bean medium roast arabica coffee (500g bag).", "RoastHouse Direct",
                        "9.80", "18.50", 11, 15, today.minusDays(2)),
                buildProduct("Packing Tape Roll", "OTH-7001", cat.get("Other"),
                        "Heavy-duty clear shipping tape (60m x 48mm).", "SecurePack Ltd.",
                        "1.80", "4.50", 72, 20, today.minusDays(1))
        );
        return productRepository.saveAll(products);
    }

    private Product buildProduct(String name, String sku, Category category, String desc,
                                 String supplier, String purchase, String selling,
                                 int qty, int minQty, LocalDate dateAdded) {
        Product p = new Product();
        p.setName(name);
        p.setSku(sku);
        p.setCategory(category);
        p.setDescription(desc);
        p.setSupplierName(supplier);
        p.setPurchasePrice(new BigDecimal(purchase));
        p.setSellingPrice(new BigDecimal(selling));
        p.setAvailableQuantity(qty);
        p.setMinimumStockLevel(minQty);
        p.setDateAdded(dateAdded);
        return p;
    }

    private void seedMovements(List<Product> products) {
        LocalDateTime now = LocalDateTime.now();
        List<StockMovement> history = List.of(
                new StockMovement(products.get(0), MovementType.STOCK_IN, 50, 0, 50, "Opening warehouse delivery", now.minusMonths(4)),
                new StockMovement(products.get(2), MovementType.STOCK_IN, 20, 0, 20, "Supplier purchase order #1042", now.minusMonths(3)),
                new StockMovement(products.get(3), MovementType.STOCK_OUT, 25, 120, 95, "Corporate stationery order", now.minusMonths(2).minusDays(4)),
                new StockMovement(products.get(1), MovementType.STOCK_OUT, 14, 22, 8, "Retail sales fulfillment", now.minusMonths(1).minusDays(6)),
                new StockMovement(products.get(6), MovementType.STOCK_OUT, 8, 8, 0, "Cleared showroom batch", now.minusDays(11)),
                new StockMovement(products.get(9), MovementType.STOCK_OUT, 4, 4, 0, "Office fit-out dispatch", now.minusDays(7)),
                new StockMovement(products.get(10), MovementType.STOCK_IN, 60, 50, 110, "Quarterly restock shipment", now.minusDays(5)),
                new StockMovement(products.get(8), MovementType.STOCK_OUT, 15, 20, 5, "Internal admin department use", now.minusDays(3)),
                new StockMovement(products.get(0), MovementType.STOCK_OUT, 8, 50, 42, "Online storefront orders", now.minusDays(2)),
                new StockMovement(products.get(12), MovementType.ADJUSTMENT, 2, 13, 11, "Cycle count correction", now.minusDays(1))
        );
        stockMovementRepository.saveAll(history);
    }
}
