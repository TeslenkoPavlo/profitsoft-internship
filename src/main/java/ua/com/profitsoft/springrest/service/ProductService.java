package ua.com.profitsoft.springrest.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ua.com.profitsoft.springrest.dto.*;
import ua.com.profitsoft.springrest.entity.Category;
import ua.com.profitsoft.springrest.entity.Product;
import ua.com.profitsoft.springrest.repository.CategoryRepository;
import ua.com.profitsoft.springrest.repository.ProductRepository;
import ua.com.profitsoft.springrest.service.specification.ProductSpecification;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    // --- МАПЕРИ ---

    private ProductDetailsDto toDetailsDto(Product product) {
        if (product == null) return null;
        CategoryDto categoryDto = categoryService.toDto(product.getCategory());
        return ProductDetailsDto.builder()
                .id(String.valueOf(product.getId()))
                .name(product.getName())
                .price(product.getPrice())
                .category(categoryDto)
                .build();
    }

    private ProductListDto toListDto(Product product) {
        if (product == null) return null;
        return ProductListDto.builder()
                .id(String.valueOf(product.getId()))
                .name(product.getName())
                .price(product.getPrice())
                .categoryName(Optional.ofNullable(product.getCategory())
                        .map(Category::getName)
                        .orElse(null))
                .build();
    }

    // --- CRUD ---

    @Transactional(readOnly = true)
    public ProductDetailsDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
        return toDetailsDto(product);
    }

    @Transactional
    public ProductDetailsDto createProduct(ProductSaveDto dto) {
        Product product = new Product();
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + dto.getCategoryId()));
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setCategory(category);
        return toDetailsDto(productRepository.save(product));
    }

    @Transactional
    public ProductDetailsDto updateProduct(Long id, ProductSaveDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + id));
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with ID: " + dto.getCategoryId()));
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setCategory(category);
        return toDetailsDto(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductListDto> getProductsList(ProductQueryDto query) {
        Specification<Product> spec = ProductSpecification.filterBy(query);
        Pageable pageable = PageRequest.of(query.getPage(), query.getSize());
        Page<Product> productPage = productRepository.findAll(spec, pageable);
        List<ProductListDto> dtoList = productPage.getContent().stream()
                .map(this::toListDto)
                .collect(Collectors.toList());
        return PageResponse.<ProductListDto>builder()
                .list(dtoList)
                .totalPages(productPage.getTotalPages())
                .totalElements(productPage.getTotalElements())
                .build();
    }

    // --- REPORT & UPLOAD ---

    @Transactional(readOnly = true)
    public byte[] getCsvReport(ProductQueryDto query) {
        Specification<Product> spec = ProductSpecification.filterBy(query);
        List<Product> products = productRepository.findAll(spec);
        StringBuilder csvBuilder = new StringBuilder();
        csvBuilder.append("ID,Name,Price,Category\n");
        for (Product product : products) {
            csvBuilder.append(product.getId()).append(",")
                    .append(escapeCsv(product.getName())).append(",")
                    .append(product.getPrice()).append(",")
                    .append(product.getCategory() != null ? escapeCsv(product.getCategory().getName()) : "")
                    .append("\n");
        }
        return csvBuilder.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Transactional
    public UploadResultDto uploadProducts(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }
        int successCount = 0;
        int failedCount = 0;
        try (InputStream inputStream = file.getInputStream()) {
            ObjectMapper mapper = new ObjectMapper();
            List<ProductSaveDto> importDtos = mapper.readValue(inputStream, new TypeReference<>() {});
            for (ProductSaveDto dto : importDtos) {
                try {
                    createProduct(dto);
                    successCount++;
                } catch (Exception e) {
                    failedCount++;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse JSON file: " + e.getMessage());
        }
        return new UploadResultDto(successCount, failedCount);
    }

    private String escapeCsv(String data) {
        if (data == null) return "";
        if (data.contains(",") || data.contains("\"") || data.contains("\n")) {
            data = data.replace("\"", "\"\"");
            return "\"" + data + "\"";
        }
        return data;
    }
}