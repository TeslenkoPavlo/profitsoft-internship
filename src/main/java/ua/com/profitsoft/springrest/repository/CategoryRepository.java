package ua.com.profitsoft.springrest.repository;

import ua.com.profitsoft.springrest.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // Цей метод Spring сам "зрозуміє" і напише запит для пошуку по імені
    // Потрібен для перевірки дублікатів
    Optional<Category> findByNameIgnoreCase(String name);
}