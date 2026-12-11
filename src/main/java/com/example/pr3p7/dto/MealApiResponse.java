package com.example.pr3p7.dto;

import lombok.Data;
import java.util.List;

@Data
public class MealApiResponse {
    private List<MealDto> meals;
}