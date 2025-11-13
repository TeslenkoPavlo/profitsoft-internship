package ua.com.profitsoft.taskfirst.entity;

/**
 * Другорядна сутність "Категорія".
 */
public class Category {
    private String name;

    // Конструктор за замовчуванням (важливий для Jackson/JAXB)
    public Category() {
    }

    public Category(String name) {
        this.name = name;
    }

    // Getters & Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}