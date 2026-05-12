package hr.algebra.jbernardic.javaweb.controller.api;

import hr.algebra.jbernardic.javaweb.model.User;
import hr.algebra.jbernardic.javaweb.model.enums.OrderStatus;
import hr.algebra.jbernardic.javaweb.model.enums.PaymentMethod;
import hr.algebra.jbernardic.javaweb.service.CartService;
import hr.algebra.jbernardic.javaweb.service.CheckoutService;
import hr.algebra.jbernardic.javaweb.service.PaypalService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/paypal")
@RequiredArgsConstructor
public class PaypalController {

    private final PaypalService paypalService;
    private final CartService cartService;
    private final CheckoutService checkoutService;

    @PostMapping("/create")
    public CompletableFuture<String> createOrder(HttpSession session) {
        return paypalService.createOrderAsync(cartService.getCartTotal(session));
    }

    @PostMapping("/capture/{id}")
    public CompletableFuture<Map<String, Object>> captureOrder(
            @PathVariable String id,
            @AuthenticationPrincipal User user,
            HttpSession session) {
        return paypalService.captureOrderAsync(id).thenApply(success -> {
            if (success) {
                checkoutService.placeOrder(user, PaymentMethod.PAYPAL, OrderStatus.PENDING, session);
            }
            return Map.of("success", success);
        });
    }
}
