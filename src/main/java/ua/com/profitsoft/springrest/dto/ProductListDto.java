package ua.com.profitsoft.springrest.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductListDto {
    private String id; // ID можемо передавати як String для гнучкості або Long
    private String name;
    private Double price;
    private String categoryName;
}