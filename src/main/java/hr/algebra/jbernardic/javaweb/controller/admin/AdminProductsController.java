package hr.algebra.jbernardic.javaweb.controller.admin;

import hr.algebra.jbernardic.javaweb.exception.NotFoundException;
import hr.algebra.jbernardic.javaweb.model.Product;
import hr.algebra.jbernardic.javaweb.service.CategoryService;
import hr.algebra.jbernardic.javaweb.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/products")
@RequiredArgsConstructor
public class AdminProductsController {

    private final ProductService productService;
    private final CategoryService categoryService;

    private static final int PAGE_SIZE = 10;

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("products",
                productService.findAll(PageRequest.of(page, PAGE_SIZE, Sort.by("name"))));
        return "admin/products";
    }

    @GetMapping("/new")
    public String newProduct(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @GetMapping("/{id}/edit")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found")));
        model.addAttribute("categories", categoryService.findAll());
        return "admin/product-form";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product) {
        productService.save(product);
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productService.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("errorMessage",
                    "Cannot delete this product — it is referenced by one or more orders.");
        }
        return "redirect:/admin/products";
    }
}
