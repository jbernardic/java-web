package hr.algebra.jbernardic.javaweb.controller.admin;

import hr.algebra.jbernardic.javaweb.exception.NotFoundException;
import hr.algebra.jbernardic.javaweb.model.enums.OrderStatus;
import hr.algebra.jbernardic.javaweb.service.CategoryService;
import hr.algebra.jbernardic.javaweb.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/admin/orders")
@RequiredArgsConstructor
public class AdminOrdersController {

    private final OrderService orderService;
    private final CategoryService categoryService;

    @GetMapping
    public String index(@RequestParam(required = false) Long categoryId,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                        Model model) {
        model.addAttribute("orders", orderService.findFiltered(
                categoryId,
                from != null ? from.atStartOfDay() : null,
                to != null ? to.atTime(23, 59, 59) : null));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedFrom", from);
        model.addAttribute("selectedTo", to);
        return "admin/orders";
    }

    @PostMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam OrderStatus status,
                               RedirectAttributes ra) {
        var order = orderService.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        if (order.getStatus() != OrderStatus.PENDING) {
            ra.addFlashAttribute("errorMessage", "Only pending orders can be updated.");
            return "redirect:/admin/orders";
        }
        orderService.updateStatus(id, status);
        ra.addFlashAttribute("successMessage",
                "Order #" + id + " marked as " + status.name().toLowerCase() + ".");
        return "redirect:/admin/orders";
    }
}
