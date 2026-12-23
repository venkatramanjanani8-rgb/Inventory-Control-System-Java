package com.codtech.stockflow.service;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.exception.ResourceNotFoundException;
import com.codtech.stockflow.model.Category;
import com.codtech.stockflow.model.Product;
import com.codtech.stockflow.model.StockStatus;
import com.codtech.stockflow.repository.ProductRepository;
import com.codtech.stockflow.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final StockMovementRepository stockMovementRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryService categoryService,
                          StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.stockMovementRepository = stockMovementRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
    }

    public List<Product> findRecentlyAdded() {
        return productRepository.findTop6ByOrderByDateAddedDescIdDesc();
    }

    public List<Product> searchAndFilter(String keyword, Long categoryId, String status,
                                         BigDecimal minPrice, BigDecimal maxPrice, String sort) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        List<Product> products = productRepository.searchProducts(normalizedKeyword, categoryId);

        if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            products = products.stream()
                    .filter(p -> p.getStockStatus().name().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }

        if (minPrice != null) {
            products = products.stream()
                    .filter(p -> p.getSellingPrice().compareTo(minPrice) >= 0)
                    .collect(Collectors.toList());
        }

        if (maxPrice != null) {
            products = products.stream()
                    .filter(p -> p.getSellingPrice().compareTo(maxPrice) <= 0)
                    .collect(Collectors.toList());
        }

        Comparator<Product> comparator = switch (sort == null ? "recent" : sort) {
            case "name_asc" -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER);
            case "name_desc" -> Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER).reversed();
            case "qty_asc" -> Comparator.comparing(Product::getAvailableQuantity);
            case "qty_desc" -> Comparator.comparing(Product::getAvailableQuantity).reversed();
            case "price_asc" -> Comparator.comparing(Product::getSellingPrice);
            case "price_desc" -> Comparator.comparing(Product::getSellingPrice).reversed();
            default -> Comparator.comparing(Product::getDateAdded).reversed()
                    .thenComparing(Product::getId, Comparator.nullsLast(Comparator.reverseOrder()));
        };

        products.sort(comparator);
        return products;
    }

    public List<Product> findLowStockProducts() {
        return productRepository.findAll().stream()
                .filter(p -> p.getStockStatus() == StockStatus.LOW_STOCK)
                .sorted(Comparator.comparing(Product::getAvailableQuantity))
                .collect(Collectors.toList());
    }

    public List<Product> findOutOfStockProducts() {
        return productRepository.findAll().stream()
                .filter(p -> p.getStockStatus() == StockStatus.OUT_OF_STOCK)
                .sorted(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public List<Product> findAlertProducts() {
        return productRepository.findAll().stream()
                .filter(p -> p.getStockStatus() != StockStatus.IN_STOCK)
                .sorted(Comparator.comparing(Product::getAvailableQuantity)
                        .thenComparing(Product::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    @Transactional
    public Product save(Product product, Long categoryId) {
        String cleanSku = product.getSku() == null ? "" : product.getSku().trim().toUpperCase();
        if (cleanSku.isEmpty()) {
            throw new BusinessValidationException("SKU / product code is required.");
        }
        product.setSku(cleanSku);

        if (product.getAvailableQuantity() == null || product.getAvailableQuantity() < 0) {
            throw new BusinessValidationException("Available quantity cannot be negative.");
        }
        if (product.getMinimumStockLevel() == null || product.getMinimumStockLevel() < 0) {
            throw new BusinessValidationException("Minimum stock level cannot be negative.");
        }

        Category category = categoryService.findById(categoryId);

        if (product.getId() == null) {
            if (productRepository.existsBySkuIgnoreCase(cleanSku)) {
                throw new BusinessValidationException("Duplicate SKU: '" + cleanSku + "' is already assigned to another product.");
            }
            product.setCategory(category);
            return productRepository.save(product);
        }

        if (productRepository.existsBySkuIgnoreCaseAndIdNot(cleanSku, product.getId())) {
            throw new BusinessValidationException("Duplicate SKU: '" + cleanSku + "' is already assigned to another product.");
        }

        Product existing = findById(product.getId());
        existing.setName(product.getName().trim());
        existing.setSku(cleanSku);
        existing.setCategory(category);
        existing.setDescription(product.getDescription());
        existing.setSupplierName(product.getSupplierName().trim());
        existing.setPurchasePrice(product.getPurchasePrice());
        existing.setSellingPrice(product.getSellingPrice());
        existing.setAvailableQuantity(product.getAvailableQuantity());
        existing.setMinimumStockLevel(product.getMinimumStockLevel());
        return productRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        stockMovementRepository.deleteByProductId(id);
        productRepository.delete(product);
    }
}
