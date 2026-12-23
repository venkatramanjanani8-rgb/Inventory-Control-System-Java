package com.codtech.stockflow.controller;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.model.Product;
import com.codtech.stockflow.service.CategoryService;
import com.codtech.stockflow.service.DashboardService;
import com.codtech.stockflow.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/inventory")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final DashboardService dashboardService;

    public ProductController(ProductService productService,
                             CategoryService categoryService,
                             DashboardService dashboardService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String listProducts(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) Long categoryId,
                               @RequestParam(required = false, defaultValue = "ALL") String status,
                               @RequestParam(required = false) BigDecimal minPrice,
                               @RequestParam(required = false) BigDecimal maxPrice,
                               @RequestParam(required = false, defaultValue = "recent") String sort,
                               Model model) {
        List<Product> products = productService.searchAndFilter(keyword, categoryId, status, minPrice, maxPrice, sort);
        model.addAttribute("activePage", "inventory");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("selectedSort", sort);
        return "inventory";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        Product product = new Product();
        product.setAvailableQuantity(0);
        product.setMinimumStockLevel(5);
        model.addAttribute("activePage", "inventory");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formMode", "create");
        return "product-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        Product product = productService.findById(id);
        model.addAttribute("activePage", "inventory");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("product", product);
        model.addAttribute("selectedCategoryId", product.getCategory().getId());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("formMode", "edit");
        return "product-form";
    }

    @PostMapping("/save")
    public String saveProduct(@Valid @ModelAttribute("product") Product product,
                              BindingResult bindingResult,
                              @RequestParam(required = false) Long categoryId,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        if (categoryId == null) {
            bindingResult.rejectValue("category", "category.required", "Please select a category.");
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("activePage", "inventory");
            model.addAttribute("summary", dashboardService.buildSummaryMetrics());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("selectedCategoryId", categoryId);
            model.addAttribute("formMode", product.getId() == null ? "create" : "edit");
            return "product-form";
        }

        try {
            boolean isCreate = product.getId() == null;
            Product saved = productService.save(product, categoryId);
            redirectAttributes.addFlashAttribute("successMessage",
                    (isCreate ? "Added " : "Updated ") + "'" + saved.getName() + "' (" + saved.getSku() + ").");
            return "redirect:/inventory";
        } catch (BusinessValidationException ex) {
            model.addAttribute("activePage", "inventory");
            model.addAttribute("summary", dashboardService.buildSummaryMetrics());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("selectedCategoryId", categoryId);
            model.addAttribute("formError", ex.getMessage());
            model.addAttribute("formMode", product.getId() == null ? "create" : "edit");
            return "product-form";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Product product = productService.findById(id);
        productService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Deleted '" + product.getName() + "' from inventory.");
        return "redirect:/inventory";
    }
}
