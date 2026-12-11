package com.example.pr3p7.service;

import com.example.pr3p7.model.FavoriteModel;
import com.example.pr3p7.repository.FavoriteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    public List<FavoriteModel> findAll() {
        return favoriteRepository.findAll();
    }

    public FavoriteModel findById(Long id) {
        return favoriteRepository.findById(id).orElse(null);
    }

    public List<FavoriteModel> findByUserId(Long userId) {
        return favoriteRepository.findByUserId(userId);
    }

    public List<FavoriteModel> findByRecipeId(Long recipeId) {
        return favoriteRepository.findByRecipeId(recipeId);
    }

    public FavoriteModel findByUserIdAndRecipeId(Long userId, Long recipeId) {
        return favoriteRepository.findByUserIdAndRecipeId(userId, recipeId).orElse(null);
    }

    public FavoriteModel save(FavoriteModel favorite) {
        favorite.setAddedAt(LocalDateTime.now());
        return favoriteRepository.save(favorite);
    }

    public void deleteById(Long id) {
        favoriteRepository.deleteById(id);
    }

    public void deleteByUserId(Long userId) {
        favoriteRepository.deleteByUserId(userId);
    }

    public void deleteByRecipeId(Long recipeId) {
        favoriteRepository.deleteByRecipeId(recipeId);
    }

    public boolean existsByUserIdAndRecipeId(Long userId, Long recipeId) {
        return favoriteRepository.findByUserIdAndRecipeId(userId, recipeId).isPresent();
    }
}