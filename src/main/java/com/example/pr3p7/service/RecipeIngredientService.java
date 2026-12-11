package com.example.pr3p7.service;

import com.example.pr3p7.model.RecipeIngredientModel;
import com.example.pr3p7.repository.RecipeIngredientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RecipeIngredientService {

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    public List<RecipeIngredientModel> findAll() {
        return recipeIngredientRepository.findAll();
    }

    public RecipeIngredientModel findById(Long id) {
        return recipeIngredientRepository.findById(id).orElse(null);
    }

    public List<RecipeIngredientModel> findByRecipeId(Long recipeId) {
        return recipeIngredientRepository.findByRecipeId(recipeId);
    }

    public List<RecipeIngredientModel> findByIngredientId(Long ingredientId) {
        return recipeIngredientRepository.findByIngredientId(ingredientId);
    }

    public RecipeIngredientModel save(RecipeIngredientModel recipeIngredient) {
        return recipeIngredientRepository.save(recipeIngredient);
    }

    public void deleteById(Long id) {
        recipeIngredientRepository.deleteById(id);
    }

    public void deleteByRecipeId(Long recipeId) {
        recipeIngredientRepository.deleteByRecipeId(recipeId);
    }
}