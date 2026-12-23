package com.codtech.stockflow.controller;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.model.Category;
import com.codtech.stockflow.service.CategoryService;
import com.codtech.stockflow.service.DashboardService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final DashboardService dashboardService;

    public CategoryController(CategoryService categoryService, DashboardService dashboardService) {
        this.categoryService = categoryService;
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String listCategories(@RequestParam(required = false) Long editId, Model model) {
        Category formCategory = editId != null ? categoryService.findById(editId) : new Category();
        model.addAttribute("activePage", "categories");
        model.addAttribute("summary", dashboardService.buildSummaryMetrics());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("productCounts", categoryService.getProductCountsByCategory());
        model.addAttribute("category", formCategory);
        model.addAttribute("isEditing", editId != null);
        return "categories";
    }

    @PostMapping("/save")
    public String saveCategory(@Valid @ModelAttribute("category") Category category,
                               BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Please enter a valid category name.");
            return "redirect:/categories";
        }
        try {
            boolean isNew = category.getId() == null;
            Category saved = categoryService.save(category);
            redirectAttributes.addFlashAttribute("successMessage",
                    (isNew ? "Created" : "Updated") + " category '" + saved.getName() + "'.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/categories";
    }

    @PostMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Category category = categoryService.findById(id);
            categoryService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Deleted category '" + category.getName() + "'.");
        } catch (BusinessValidationException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
