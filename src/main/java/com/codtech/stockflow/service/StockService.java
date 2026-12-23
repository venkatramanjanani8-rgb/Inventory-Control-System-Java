package com.codtech.stockflow.service;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.model.MovementType;
import com.codtech.stockflow.model.Product;
import com.codtech.stockflow.model.StockMovement;
import com.codtech.stockflow.repository.ProductRepository;
import com.codtech.stockflow.repository.StockMovementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class StockService {

    private final ProductRepository productRepository;
    private final ProductService productService;
    private final StockMovementRepository stockMovementRepository;

    public StockService(ProductRepository productRepository,
                        ProductService productService,
                        StockMovementRepository stockMovementRepository) {
        this.productRepository = productRepository;
        this.productService = productService;
        this.stockMovementRepository = stockMovementRepository;
    }

    public List<StockMovement> findAllMovements() {
        return stockMovementRepository.findAllByOrderByMovedAtDescIdDesc();
    }

    public List<StockMovement> findRecentMovements() {
        return stockMovementRepository.findTop15ByOrderByMovedAtDescIdDesc();
    }

    public List<StockMovement> filterByDateRange(LocalDate from, LocalDate to) {
        if (from == null && to == null) {
            return findAllMovements();
        }
        LocalDateTime start = from != null ? from.atStartOfDay() : LocalDate.of(2000, 1, 1).atStartOfDay();
        LocalDateTime end = to != null ? to.atTime(LocalTime.MAX) : LocalDate.of(2100, 12, 31).atTime(LocalTime.MAX);
        return stockMovementRepository.findByMovedAtBetweenOrderByMovedAtDescIdDesc(start, end);
    }

    @Transactional
    public StockMovement recordMovement(Long productId, MovementType type, int quantity, String reason) {
        Product product = productService.findById(productId);
        int previousStock = product.getAvailableQuantity();
        int updatedStock;
        int loggedDelta;

        if (type == null) {
            throw new BusinessValidationException("Movement type is required.");
        }

        switch (type) {
            case STOCK_IN -> {
                if (quantity <= 0) {
                    throw new BusinessValidationException("Stock In quantity must be greater than zero.");
                }
                updatedStock = previousStock + quantity;
                loggedDelta = quantity;
            }
            case STOCK_OUT -> {
                if (quantity <= 0) {
                    throw new BusinessValidationException("Stock Out quantity must be greater than zero.");
                }
                if (quantity > previousStock) {
                    throw new BusinessValidationException(
                            "Insufficient stock for '" + product.getName() + "'. Available: " +
                                    previousStock + ", requested Stock Out: " + quantity + ".");
                }
                updatedStock = previousStock - quantity;
                loggedDelta = quantity;
            }
            case ADJUSTMENT -> {
                if (quantity < 0) {
                    throw new BusinessValidationException("Adjusted stock quantity cannot be negative.");
                }
                updatedStock = quantity;
                loggedDelta = Math.abs(updatedStock - previousStock);
            }
            default -> throw new BusinessValidationException("Unsupported movement type.");
        }

        if (updatedStock < 0) {
            throw new BusinessValidationException("Resulting stock quantity cannot be negative.");
        }

        product.setAvailableQuantity(updatedStock);
        productRepository.save(product);

        String cleanReason = (reason != null && !reason.isBlank())
                ? reason.trim()
                : type.getLabel() + " recorded";

        StockMovement movement = new StockMovement(
                product,
                type,
                loggedDelta,
                previousStock,
                updatedStock,
                cleanReason,
                LocalDateTime.now()
        );
        return stockMovementRepository.save(movement);
    }
}
