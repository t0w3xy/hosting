package com.example.pr3p7.service;

import com.example.pr3p7.model.IngredientModel;
import com.example.pr3p7.repository.IngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class IngredientService {

    @Autowired
    private IngredientRepository ingredientRepository;

    public List<IngredientModel> findAll() {
        return ingredientRepository.findAll();
    }

    public IngredientModel findById(Long id) {
        return ingredientRepository.findById(id).orElse(null);
    }

    public IngredientModel findByName(String name) {
        return ingredientRepository.findByName(name).orElse(null);
    }

    public List<IngredientModel> findByNameContaining(String name) {
        return ingredientRepository.findByNameContainingIgnoreCase(name);
    }

    public IngredientModel save(IngredientModel ingredient) {
        return ingredientRepository.save(ingredient);
    }

    public void deleteById(Long id) {
        ingredientRepository.deleteById(id);
    }

    public boolean existsByName(String name) {
        return ingredientRepository.existsByName(name);
    }
}