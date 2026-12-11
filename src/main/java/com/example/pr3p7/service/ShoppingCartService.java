package com.example.pr3p7.service;

import com.example.pr3p7.model.ShoppingCartModel;
import com.example.pr3p7.repository.ShoppingCartRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ShoppingCartService {

    @Autowired
    private ShoppingCartRepository shoppingCartRepository;

    public List<ShoppingCartModel> findAll() {
        return shoppingCartRepository.findAll();
    }

    public ShoppingCartModel findById(Long id) {
        return shoppingCartRepository.findById(id).orElse(null);
    }

    public List<ShoppingCartModel> findByUserId(Long userId) {
        return shoppingCartRepository.findByUserId(userId);
    }

    public List<ShoppingCartModel> findByIngredientId(Long ingredientId) {
        return shoppingCartRepository.findByIngredientId(ingredientId);
    }

    public ShoppingCartModel findByUserIdAndIngredientId(Long userId, Long ingredientId) {
        return shoppingCartRepository.findByUserIdAndIngredientId(userId, ingredientId);
    }

    public ShoppingCartModel addToCart(ShoppingCartModel item) {
        ShoppingCartModel existing = shoppingCartRepository.findByUserIdAndIngredientId(
                item.getUserId(), item.getIngredientId()
        );
        if (existing != null) {
            existing.setQuantity(existing.getQuantity().add(item.getQuantity()));
            return shoppingCartRepository.save(existing);
        } else {
            return shoppingCartRepository.save(item);
        }
    }

    public ShoppingCartModel updateCartItem(ShoppingCartModel item) {
        return shoppingCartRepository.save(item);
    }

    public void deleteFromCart(Long id) {
        shoppingCartRepository.deleteById(id);
    }

    public void clearCart(Long userId) {
        shoppingCartRepository.deleteByUserId(userId);
    }
}