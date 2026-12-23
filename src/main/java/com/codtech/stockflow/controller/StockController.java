package com.codtech.stockflow.controller;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.model.MovementType;
import com.codtech.stockflow.model.StockMovement;
import com.codtech.stockflow.service.DashboardService;
import com.codtech.stockflow.service.ProductService;
import com.codtech.stockflow.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stockService;
    private final ProductService productService;
    private final DashboardService dashboardService;

    public StockController(StockService stockService,
                           ProductService productService,
                           DashboardService dashboardService) {
        this.stockService = stockService;
        this.productService = productService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String stockPage(@RequestParam(required = false) Long productId, Model model) {
        model.addAttribute("activePage", "stock");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("products", productService.findAll());
        model.addAttribute("movements", stockService.findAllMovements());
        model.addAttribute("movementTypes", MovementType.values());
        model.addAttribute("selectedProductId", productId);
        return "stock";
    }

    @PostMapping("/move")
    public String recordMovement(@RequestParam Long productId,
                                 @RequestParam MovementType movementType,
                                 @RequestParam int quantity,
                                 @RequestParam(required = false) String reason,
                                 RedirectAttributes redirectAttributes) {
        try {
            StockMovement movement = stockService.recordMovement(productId, movementType, quantity, reason);
            redirectAttributes.addFlashAttribute("successMessage",
                    movement.getMovementType().getLabel() + " recorded for '" + movement.getProduct().getName() +
                            "'. Stock updated from " + movement.getPreviousStock() + " to " + movement.getUpdatedStock() + ".");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/stock?productId=" + productId;
    }
}
