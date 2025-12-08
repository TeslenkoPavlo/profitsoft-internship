package ua.com.profitsoft.springrest.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CategoryDto {
    private Long id;

    // Валідація обов'язковості імені (для POST/PUT)
    @NotBlank(message = "Category name is required")
    private String name;
}