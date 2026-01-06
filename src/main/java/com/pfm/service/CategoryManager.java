package com.pfm.service;

import com.pfm.model.Category;
import com.pfm.repository.Repository;

import java.util.List;

public class CategoryManager {
    private final Repository<Category> categoryRepository;

    public CategoryManager(Repository<Category> categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public void addCategory(String name, String description, String type) {
        Category category = new Category(name, description, type);
        categoryRepository.save(category);
    }

    public void updateCategory(Category category) {
        categoryRepository.save(category);
    }

    public void deleteCategory(String id) {
        categoryRepository.delete(id);
    }
}
