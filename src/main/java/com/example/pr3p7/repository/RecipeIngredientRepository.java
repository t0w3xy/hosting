package com.example.pr3p7.repository;

import com.example.pr3p7.model.RecipeIngredientModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeIngredientRepository extends JpaRepository<RecipeIngredientModel, Long> {

    List<RecipeIngredientModel> findByRecipeId(Long recipeId);

    List<RecipeIngredientModel> findByIngredientId(Long ingredientId);

    void deleteByRecipeId(Long recipeId);
}