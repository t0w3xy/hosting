package com.example.pr3p7.repository;

import com.example.pr3p7.model.ShoppingCartModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShoppingCartRepository extends JpaRepository<ShoppingCartModel, Long> {

    List<ShoppingCartModel> findByUserId(Long userId);

    List<ShoppingCartModel> findByIngredientId(Long ingredientId);

    ShoppingCartModel findByUserIdAndIngredientId(Long userId, Long ingredientId);

    void deleteByUserId(Long userId);
}