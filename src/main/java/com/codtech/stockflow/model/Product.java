package com.codtech.stockflow.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Product name is required.")
    @Size(max = 120, message = "Product name must be 120 characters or fewer.")
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank(message = "SKU / product code is required.")
    @Size(max = 40, message = "SKU must be 40 characters or fewer.")
    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @NotNull(message = "Category is required.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Size(max = 500, message = "Description must be 500 characters or fewer.")
    @Column(length = 500)
    private String description;

    @NotBlank(message = "Supplier name is required.")
    @Size(max = 100, message = "Supplier name must be 100 characters or fewer.")
    @Column(name = "supplier_name", nullable = false, length = 100)
    private String supplierName;

    @NotNull(message = "Purchase price is required.")
    @DecimalMin(value = "0.00", message = "Purchase price cannot be negative.")
    @Column(name = "purchase_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal purchasePrice;

    @NotNull(message = "Selling price is required.")
    @DecimalMin(value = "0.00", message = "Selling price cannot be negative.")
    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @NotNull(message = "Available quantity is required.")
    @Min(value = 0, message = "Available quantity cannot be negative.")
    @Column(name = "available_quantity", nullable = false)
    private Integer availableQuantity;

    @NotNull(message = "Minimum stock level is required.")
    @Min(value = 0, message = "Minimum stock level cannot be negative.")
    @Column(name = "minimum_stock_level", nullable = false)
    private Integer minimumStockLevel;

    @Column(name = "date_added", nullable = false)
    private LocalDate dateAdded;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public Product() {
    }

    @PrePersist
    protected void onCreate() {
        if (this.dateAdded == null) {
            this.dateAdded = LocalDate.now();
        }
        this.updatedAt = LocalDateTime.now();
        if (this.sku != null) {
            this.sku = this.sku.trim().toUpperCase();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
        if (this.sku != null) {
            this.sku = this.sku.trim().toUpperCase();
        }
    }

    @Transient
    public StockStatus getStockStatus() {
        int qty = this.availableQuantity != null ? this.availableQuantity : 0;
        int min = this.minimumStockLevel != null ? this.minimumStockLevel : 0;
        if (qty <= 0) {
            return StockStatus.OUT_OF_STOCK;
        }
        if (qty <= min) {
            return StockStatus.LOW_STOCK;
        }
        return StockStatus.IN_STOCK;
    }

    @Transient
    public BigDecimal getInventoryValue() {
        if (this.purchasePrice == null || this.availableQuantity == null) {
            return BigDecimal.ZERO;
        }
        return this.purchasePrice.multiply(BigDecimal.valueOf(this.availableQuantity));
    }

    @Transient
    public BigDecimal getRetailValue() {
        if (this.sellingPrice == null || this.availableQuantity == null) {
            return BigDecimal.ZERO;
        }
        return this.sellingPrice.multiply(BigDecimal.valueOf(this.availableQuantity));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getMinimumStockLevel() {
        return minimumStockLevel;
    }

    public void setMinimumStockLevel(Integer minimumStockLevel) {
        this.minimumStockLevel = minimumStockLevel;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
