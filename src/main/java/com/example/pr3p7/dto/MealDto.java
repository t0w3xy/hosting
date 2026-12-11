package com.example.pr3p7.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Рецепт из TheMealDB API")
public class MealDto {

    @JsonProperty("idMeal")
    @Schema(description = "ID рецепта", example = "52772")
    private String idMeal;

    @JsonProperty("strMeal")
    @Schema(description = "Название", example = "Teriyaki Chicken Casserole")
    private String strMeal;

    @JsonProperty("strCategory")
    @Schema(description = "Категория", example = "Chicken")
    private String strCategory;

    @JsonProperty("strArea")
    @Schema(description = "Кухня", example = "Japanese")
    private String strArea;

    @JsonProperty("strInstructions")
    @Schema(description = "Инструкция")
    private String strInstructions;

    @JsonProperty("strMealThumb")
    @Schema(description = "URL изображения")
    private String strMealThumb;

    @JsonProperty("strYoutube")
    @Schema(description = "Ссылка на YouTube видео", example = "https://www.youtube.com/watch?v=4aZr5hZXP_s")
    private String strYoutube;

    @JsonProperty("strSource")
    private String strSource;

    @JsonProperty("strIngredient1") private String strIngredient1;
    @JsonProperty("strIngredient2") private String strIngredient2;
    @JsonProperty("strIngredient3") private String strIngredient3;
    @JsonProperty("strIngredient4") private String strIngredient4;
    @JsonProperty("strIngredient5") private String strIngredient5;
    @JsonProperty("strIngredient6") private String strIngredient6;
    @JsonProperty("strIngredient7") private String strIngredient7;
    @JsonProperty("strIngredient8") private String strIngredient8;
    @JsonProperty("strIngredient9") private String strIngredient9;
    @JsonProperty("strIngredient10") private String strIngredient10;
    @JsonProperty("strIngredient11") private String strIngredient11;
    @JsonProperty("strIngredient12") private String strIngredient12;
    @JsonProperty("strIngredient13") private String strIngredient13;
    @JsonProperty("strIngredient14") private String strIngredient14;
    @JsonProperty("strIngredient15") private String strIngredient15;

    @JsonProperty("strMeasure1") private String strMeasure1;
    @JsonProperty("strMeasure2") private String strMeasure2;
    @JsonProperty("strMeasure3") private String strMeasure3;
    @JsonProperty("strMeasure4") private String strMeasure4;
    @JsonProperty("strMeasure5") private String strMeasure5;
    @JsonProperty("strMeasure6") private String strMeasure6;
    @JsonProperty("strMeasure7") private String strMeasure7;
    @JsonProperty("strMeasure8") private String strMeasure8;
    @JsonProperty("strMeasure9") private String strMeasure9;
    @JsonProperty("strMeasure10") private String strMeasure10;
    @JsonProperty("strMeasure11") private String strMeasure11;
    @JsonProperty("strMeasure12") private String strMeasure12;
    @JsonProperty("strMeasure13") private String strMeasure13;
    @JsonProperty("strMeasure14") private String strMeasure14;
    @JsonProperty("strMeasure15") private String strMeasure15;

    public List<String[]> getIngredientsWithMeasures() {
        List<String[]> list = new ArrayList<>();
        String[][] pairs = {
                {strIngredient1, strMeasure1}, {strIngredient2, strMeasure2},
                {strIngredient3, strMeasure3}, {strIngredient4, strMeasure4},
                {strIngredient5, strMeasure5}, {strIngredient6, strMeasure6},
                {strIngredient7, strMeasure7}, {strIngredient8, strMeasure8},
                {strIngredient9, strMeasure9}, {strIngredient10, strMeasure10},
                {strIngredient11, strMeasure11}, {strIngredient12, strMeasure12},
                {strIngredient13, strMeasure13}, {strIngredient14, strMeasure14},
                {strIngredient15, strMeasure15}
        };
        for (String[] pair : pairs) {
            if (pair[0] != null && !pair[0].trim().isEmpty()) {
                list.add(pair);
            }
        }
        return list;
    }
}