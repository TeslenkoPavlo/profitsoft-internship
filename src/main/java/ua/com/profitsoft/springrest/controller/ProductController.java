package ua.com.profitsoft.springrest.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ua.com.profitsoft.springrest.dto.*;
import ua.com.profitsoft.springrest.service.ProductService;

@RestController
@RequestMapping("/api/products") // Або /api/entity1, як в завданні
@RequiredArgsConstructor
@Tag(name = "Product API", description = "Management of products")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/{id}")
    @Operation(summary = "Get product details by ID")
    public ProductDetailsDto get(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new product")
    public ProductDetailsDto create(@RequestBody ProductSaveDto dto) {
        return productService.createProduct(dto);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product")
    public ProductDetailsDto update(@PathVariable Long id, @RequestBody ProductSaveDto dto) {
        return productService.updateProduct(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a product")
    public void delete(@PathVariable Long id) {
        productService.deleteProduct(id);
    }

    @PostMapping("/_list")
    @Operation(summary = "Get paginated list of products with filtering")
    public PageResponse<ProductListDto> list(@RequestBody ProductQueryDto dto) {
        return productService.getProductsList(dto);
    }

    @PostMapping("/_report")
    @Operation(summary = "Download CSV report based on filter criteria")
    public ResponseEntity<Resource> report(@RequestBody ProductQueryDto dto) {
        byte[] bytes = productService.getCsvReport(dto);
        ByteArrayResource resource = new ByteArrayResource(bytes);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=products.csv")
                .contentLength(bytes.length)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload JSON file with products")
    public UploadResultDto upload(@RequestParam("file") MultipartFile file) {
        return productService.uploadProducts(file);
    }
}