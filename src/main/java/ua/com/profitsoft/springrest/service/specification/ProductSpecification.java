package ua.com.profitsoft.springrest.service.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;
import ua.com.profitsoft.springrest.dto.ProductQueryDto;
import ua.com.profitsoft.springrest.entity.Category;
import ua.com.profitsoft.springrest.entity.Product;

import java.util.ArrayList;
import java.util.List;

// Використовуємо JpaSpecificationExecutor для динамічної побудови запитів
public class ProductSpecification {

    public static Specification<Product> filterBy(ProductQueryDto query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. Фільтрація за ім'ям товару (частковий збіг, case-insensitive)
            if (StringUtils.hasText(query.getName())) {
                String likeName = "%" + query.getName().toLowerCase() + "%";
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), likeName));
            }

            // 2. Фільтрація за ID категорії (Сутність 2)
            if (query.getCategoryId() != null) {
                // Робимо JOIN до сутності Category
                Join<Product, Category> categoryJoin = root.join("category");
                predicates.add(criteriaBuilder.equal(categoryJoin.get("id"), query.getCategoryId()));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}