package com.example.pr3p7.repository;

import com.example.pr3p7.model.FavoriteModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<FavoriteModel, Long> {

    List<FavoriteModel> findByUserId(Long userId);

    List<FavoriteModel> findByRecipeId(Long recipeId);

    Optional<FavoriteModel> findByUserIdAndRecipeId(Long userId, Long recipeId);

    void deleteByUserId(Long userId);

    void deleteByRecipeId(Long recipeId);
}