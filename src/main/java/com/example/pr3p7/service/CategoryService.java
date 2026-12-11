package com.example.pr3p7.service;

import com.example.pr3p7.model.CategoryModel;
import com.example.pr3p7.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    public List<CategoryModel> findAll() {
        return categoryRepository.findAll();
    }

    public CategoryModel findById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public CategoryModel findByName(String name) {
        return categoryRepository.findByName(name).orElse(null);
    }

    public CategoryModel save(CategoryModel category) {
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }

    public boolean existsByName(String name) {
        return categoryRepository.existsByName(name);
    }
}