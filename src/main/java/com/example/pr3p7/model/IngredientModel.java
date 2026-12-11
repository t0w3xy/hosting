package com.example.pr3p7.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ingredients")
public class IngredientModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String unit;

    @Column(precision = 10, scale = 2)
    private BigDecimal price;

    public IngredientModel() {}

    public IngredientModel(String name, String unit) {
        this.name = name;
        this.unit = unit;
        this.price = BigDecimal.ZERO;
    }

    public IngredientModel(String name, String unit, BigDecimal price) {
        this.name = name;
        this.unit = unit;
        this.price = price;
    }

    // Геттеры и сеттеры
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
}