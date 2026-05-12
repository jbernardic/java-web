package hr.algebra.jbernardic.javaweb.controller;

import hr.algebra.jbernardic.javaweb.model.User;
import hr.algebra.jbernardic.javaweb.model.enums.OrderStatus;
import hr.algebra.jbernardic.javaweb.model.enums.PaymentMethod;
import hr.algebra.jbernardic.javaweb.service.CheckoutService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/checkout/cash")
    public String checkoutCash(@AuthenticationPrincipal User user,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        checkoutService.placeOrder(user, PaymentMethod.CASH, OrderStatus.PENDING, session);
        redirectAttributes.addFlashAttribute("orderSuccess", true);
        return "redirect:/cart";
    }
}
