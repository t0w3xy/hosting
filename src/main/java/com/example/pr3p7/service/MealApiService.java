package com.example.pr3p7.service;

import com.example.pr3p7.dto.MealApiResponse;
import com.example.pr3p7.dto.MealDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

@Service
public class MealApiService {

    private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";

    @Autowired
    private RestTemplate restTemplate;

    public List<MealDto> searchMeals(String query) {
        if (query == null || query.trim().isEmpty()) return Collections.emptyList();
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "search.php")
                .queryParam("s", query).toUriString();
        try {
            MealApiResponse response = restTemplate.getForObject(url, MealApiResponse.class);
            return response != null && response.getMeals() != null
                    ? response.getMeals() : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public MealDto getMealById(String id) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "lookup.php")
                .queryParam("i", id).toUriString();
        try {
            MealApiResponse response = restTemplate.getForObject(url, MealApiResponse.class);
            if (response != null && response.getMeals() != null && !response.getMeals().isEmpty()) {
                return response.getMeals().get(0);
            }
        } catch (Exception e) { }
        return null;
    }

    public MealDto getRandomMeal() {
        try {
            MealApiResponse response = restTemplate.getForObject(BASE_URL + "random.php",
                    MealApiResponse.class);
            if (response != null && response.getMeals() != null && !response.getMeals().isEmpty()) {
                return response.getMeals().get(0);
            }
        } catch (Exception e) { }
        return null;
    }

    public List<MealDto> searchByCategory(String category) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "filter.php")
                .queryParam("c", category).toUriString();
        try {
            MealApiResponse response = restTemplate.getForObject(url, MealApiResponse.class);
            return response != null && response.getMeals() != null
                    ? response.getMeals() : Collections.emptyList();
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    public String getYouTubeVideoId(String youtubeUrl) {
        if (youtubeUrl == null || youtubeUrl.trim().isEmpty()) {
            return null;
        }

        try {
            String url = youtubeUrl.trim();

            if (url.contains("watch?v=")) {
                String[] parts = url.split("watch\\?v=", 2);  // ← ЭКРАНИРУЕМ ?
                if (parts.length >= 2) {
                    return parts[1].split("&", 2)[0];
                }
            }

            if (url.contains("youtu.be/")) {
                String[] parts = url.split("youtu\\.be/", 2);  // ← ЭКРАНИРУЕМ .
                if (parts.length >= 2) {
                    return parts[1].split("\\?", 2)[0];
                }
            }

            if (url.contains("/embed/")) {
                String[] parts = url.split("/embed/", 2);
                if (parts.length >= 2) {
                    return parts[1].split("\\?", 2)[0];
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка парсинга YouTube: " + youtubeUrl + " — " + e.getMessage());
        }
        return null;
    }
}