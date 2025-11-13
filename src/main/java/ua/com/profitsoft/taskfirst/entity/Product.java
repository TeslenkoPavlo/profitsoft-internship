package ua.com.profitsoft.taskfirst.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Основна сутність "Товар".
 */
public class Product {

    private String name;
    private double price;

    // Відносини Багато-до-Одного
    private Category category;

    // Текстовий атрибут з кількома значеннями (для статистики)
    private String tags; // Наприклад: "техніка, смартфон, android"

    // Інший атрибут для статистики
    @JsonProperty("release_year") // В JSON файлі поле буде називатись "release_year"
    private int releaseYear;


    // Getters & Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }
}