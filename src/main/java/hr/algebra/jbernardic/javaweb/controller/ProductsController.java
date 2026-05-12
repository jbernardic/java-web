package hr.algebra.jbernardic.javaweb.controller;

import hr.algebra.jbernardic.javaweb.service.CategoryService;
import hr.algebra.jbernardic.javaweb.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
class ProductsController {

    private final ProductService productService;
    private final CategoryService categoryService;

    private static final int PAGE_SIZE = 6;

    @GetMapping("/")
    public String index(@RequestParam(required = false) Long categoryId,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        var pageable = PageRequest.of(page, PAGE_SIZE, Sort.by("name"));
        var productPage = categoryId != null
                ? productService.findByCategory(categoryId, pageable)
                : productService.findAll(pageable);
        model.addAttribute("products", productPage);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategoryId", categoryId);
        return "products";
    }
}
