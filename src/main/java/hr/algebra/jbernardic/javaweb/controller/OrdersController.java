package hr.algebra.jbernardic.javaweb.controller;

import hr.algebra.jbernardic.javaweb.exception.NotFoundException;
import hr.algebra.jbernardic.javaweb.model.User;
import hr.algebra.jbernardic.javaweb.model.enums.OrderStatus;
import hr.algebra.jbernardic.javaweb.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
class OrdersController {

    private final OrderService orderService;

    @GetMapping
    public String index(@AuthenticationPrincipal User user, Model model) {
        model.addAttribute("orders", orderService.findByUserId(user.getId()));
        return "orders";
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id,
                         @AuthenticationPrincipal User user,
                         RedirectAttributes redirectAttributes) {
        var order = orderService.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new NotFoundException("Order not found");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            redirectAttributes.addFlashAttribute("errorMessage", "Only pending orders can be cancelled.");
            return "redirect:/orders";
        }
        orderService.updateStatus(id, OrderStatus.CANCELLED);
        redirectAttributes.addFlashAttribute("successMessage", "Order #" + id + " cancelled.");
        return "redirect:/orders";
    }
}
