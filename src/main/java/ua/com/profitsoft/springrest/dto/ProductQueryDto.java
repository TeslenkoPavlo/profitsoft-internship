package ua.com.profitsoft.springrest.dto;

import lombok.Data;

@Data
public class ProductQueryDto {
    private String name;
    private Long categoryId;

    // Пагінація: значення за замовчуванням
    private int page = 0;
    private int size = 10;
}