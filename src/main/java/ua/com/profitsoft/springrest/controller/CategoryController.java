package ua.com.profitsoft.springrest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ua.com.profitsoft.springrest.dto.CategoryDto;
import ua.com.profitsoft.springrest.service.CategoryService;

import java.util.List;

@RestController
@RequestMapping("/api/categories") // Змінив на множину згідно REST стандартів, або лиши як в завданні /api/entity2
@RequiredArgsConstructor
@Tag(name = "Category API", description = "Management of categories")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Get all categories")
    public List<CategoryDto> getAll() {
        return categoryService.getAllCategories();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new category")
    public CategoryDto create(@RequestBody CategoryDto dto) {
        return categoryService.saveOrUpdateCategory(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing category")
    public CategoryDto update(@PathVariable Long id, @RequestBody CategoryDto dto) {
        // Встановлюємо ID з URL в DTO для безпеки
        dto.setId(id);
        return categoryService.saveOrUpdateCategory(dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a category")
    public void delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}