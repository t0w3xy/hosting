package com.example.pr3p7.service;

import com.example.pr3p7.model.RecipeModel;
import com.example.pr3p7.repository.FavoriteRepository;
import com.example.pr3p7.repository.RecipeIngredientRepository;
import com.example.pr3p7.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RecipeService {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private RecipeIngredientRepository recipeIngredientRepository;

    public List<RecipeModel> findAll() {
        return recipeRepository.findAll();
    }

    public RecipeModel findById(Long id) {
        return recipeRepository.findById(id).orElse(null);
    }

    public List<RecipeModel> findByTitleContaining(String title) {
        if (title == null || title.trim().isEmpty()) {
            return findAll();
        }
        return recipeRepository.findByTitleContainingIgnoreCase(title);
    }

    public List<RecipeModel> findByCategoryId(Long categoryId) {
        return recipeRepository.findByCategoryId(categoryId);
    }

    public List<RecipeModel> findByAuthorId(Long authorId) {
        return recipeRepository.findByAuthorId(authorId);
    }


    public RecipeModel save(RecipeModel recipe) {
        return recipeRepository.save(recipe);
    }


    public void deleteById(Long id) {
        favoriteRepository.deleteByRecipeId(id);

        recipeIngredientRepository.deleteByRecipeId(id);

        recipeRepository.deleteById(id);
    }
}