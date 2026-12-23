package com.codtech.stockflow.repository;

import com.codtech.stockflow.model.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findAllByOrderByMovedAtDescIdDesc();
    List<StockMovement> findTop15ByOrderByMovedAtDescIdDesc();
    List<StockMovement> findByProductIdOrderByMovedAtDescIdDesc(Long productId);
    List<StockMovement> findByMovedAtBetweenOrderByMovedAtDescIdDesc(LocalDateTime start, LocalDateTime end);
    void deleteByProductId(Long productId);
}
