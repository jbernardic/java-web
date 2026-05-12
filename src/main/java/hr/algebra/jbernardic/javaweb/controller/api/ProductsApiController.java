package hr.algebra.jbernardic.javaweb.controller.api;

import hr.algebra.jbernardic.javaweb.dto.ProductRequest;
import hr.algebra.jbernardic.javaweb.exception.NotFoundException;
import hr.algebra.jbernardic.javaweb.model.Product;
import hr.algebra.jbernardic.javaweb.service.CategoryService;
import hr.algebra.jbernardic.javaweb.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductsApiController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public List<Product> getAll(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "20") int size) {
        return productService.findAll(PageRequest.of(page, size, Sort.by("name"))).getContent();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public Product create(@Valid @RequestBody ProductRequest request) {
        var product = new Product();
        applyRequest(product, request);
        return productService.save(product);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        var product = productService.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
        applyRequest(product, request);
        return productService.save(product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        if (productService.findById(id).isEmpty()) throw new NotFoundException("Product not found");
        productService.deleteById(id);
    }

    private void applyRequest(Product product, ProductRequest req) {
        var category = categoryService.findById(req.categoryId())
                .orElseThrow(() -> new NotFoundException("Category not found"));
        product.setName(req.name());
        product.setBrand(req.brand());
        product.setDescription(req.description());
        product.setPrice(req.price());
        product.setImageUrl(req.imageUrl());
        product.setCategory(category);
    }
}
