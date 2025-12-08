package ua.com.profitsoft.springrest.service;

import ua.com.profitsoft.springrest.dto.CategoryDto;
import ua.com.profitsoft.springrest.entity.Category;
import ua.com.profitsoft.springrest.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    // Впроваджуємо наш репозиторій
    private final CategoryRepository categoryRepository;

    // Мапер: Entity -> DTO
    public CategoryDto toDto(Category category) {
        if (category == null) return null;
        return new CategoryDto(category.getId(), category.getName());
    }

    // GET /api/entity2 (Повертає список всіх категорій)
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // POST /api/entity2 та PUT /api/entity2/{id} (Створення та Оновлення)
    @Transactional
    public CategoryDto saveOrUpdateCategory(CategoryDto dto) {
        // 1. Контроль унікальності найменувань Сутності 2 (вимога завдання)
        categoryRepository.findByNameIgnoreCase(dto.getName())
                .ifPresent(existingCategory -> {
                    // Перевіряємо, чи існує об'єкт з таким ім'ям, і чи це НЕ той самий об'єкт, який ми оновлюємо
                    if (dto.getId() == null || !dto.getId().equals(existingCategory.getId())) {
                        throw new IllegalArgumentException("Category with name '" + dto.getName() + "' already exists.");
                    }
                });

        Category category;
        if (dto.getId() != null) {
            // Оновлення (PUT)
            category = categoryRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Category not found with ID: " + dto.getId()));
            category.setName(dto.getName());
        } else {
            // Створення (POST)
            category = new Category();
            category.setName(dto.getName());
        }

        Category savedCategory = categoryRepository.save(category);
        return toDto(savedCategory);
    }

    // DELETE /api/entity2/{id} (Видалення)
    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.deleteById(id);
    }
}