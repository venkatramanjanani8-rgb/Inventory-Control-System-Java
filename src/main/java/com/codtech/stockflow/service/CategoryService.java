package com.codtech.stockflow.service;

import com.codtech.stockflow.exception.BusinessValidationException;
import com.codtech.stockflow.exception.ResourceNotFoundException;
import com.codtech.stockflow.model.Category;
import com.codtech.stockflow.repository.CategoryRepository;
import com.codtech.stockflow.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> findAll() {
        List<Category> list = categoryRepository.findAll();
        list.sort(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
    }

    public Map<Long, Long> getProductCountsByCategory() {
        Map<Long, Long> counts = new LinkedHashMap<>();
        for (Category category : findAll()) {
            counts.put(category.getId(), productRepository.countByCategoryId(category.getId()));
        }
        return counts;
    }

    @Transactional
    public Category save(Category category) {
        String cleanName = category.getName() == null ? "" : category.getName().trim();
        if (cleanName.isEmpty()) {
            throw new BusinessValidationException("Category name is required.");
        }
        category.setName(cleanName);

        if (category.getId() == null) {
            if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
                throw new BusinessValidationException("A category named '" + cleanName + "' already exists.");
            }
        } else {
            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(cleanName, category.getId())) {
                throw new BusinessValidationException("Another category named '" + cleanName + "' already exists.");
            }
            Category existing = findById(category.getId());
            existing.setName(cleanName);
            existing.setDescription(category.getDescription());
            existing.setAccentColor(category.getAccentColor());
            return categoryRepository.save(existing);
        }

        return categoryRepository.save(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        long assignedCount = productRepository.countByCategoryId(id);
        if (assignedCount > 0) {
            throw new BusinessValidationException(
                    "Cannot delete '" + category.getName() + "' because " + assignedCount +
                            " product(s) are assigned to it. Reassign or remove those products first.");
        }
        categoryRepository.delete(category);
    }
}
