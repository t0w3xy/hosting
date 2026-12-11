package com.example.pr3p7.repository;

import com.example.pr3p7.model.RecipeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<RecipeModel, Long> {

    List<RecipeModel> findByTitleContainingIgnoreCase(String title);

    List<RecipeModel> findByCategoryId(Long categoryId);

    List<RecipeModel> findByAuthorId(Long authorId);
}