package hr.algebra.jbernardic.javaweb.controller;

import hr.algebra.jbernardic.javaweb.service.CartService;
import hr.algebra.jbernardic.javaweb.service.ProductService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
class CartController {

    private final CartService cartService;
    private final ProductService productService;

    @Value("${paypal.client-id}")
    private String paypalClientId;

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        model.addAttribute("items", cartService.getCartItems(session));
        model.addAttribute("cartTotal", cartService.getCartTotal(session));
        model.addAttribute("paypalSdkUrl",
                "https://www.paypal.com/sdk/js?client-id=" + paypalClientId + "&components=buttons&currency=EUR");
        return "cart";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestHeader(value = "Referer", defaultValue = "/") String referer,
                            HttpSession session) {
        productService.findById(productId).ifPresent(p -> cartService.addToCart(session, p));
        return "redirect:" + referer;
    }

    @PostMapping("/cart/update")
    public String updateQuantity(@RequestParam Long productId,
                                 @RequestParam int quantity,
                                 HttpSession session) {
        cartService.updateQuantity(session, productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long productId, HttpSession session) {
        cartService.removeFromCart(session, productId);
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart(HttpSession session) {
        cartService.clearCart(session);
        return "redirect:/cart";
    }
}
