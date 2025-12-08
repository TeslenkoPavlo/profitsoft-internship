package ua.com.profitsoft.springrest.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductDetailsDto {
    private String id;
    private String name;
    private Double price;
    private CategoryDto category; // Вкладений об'єкт категорії
}