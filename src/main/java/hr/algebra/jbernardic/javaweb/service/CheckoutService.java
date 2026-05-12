package hr.algebra.jbernardic.javaweb.service;

import hr.algebra.jbernardic.javaweb.model.*;
import hr.algebra.jbernardic.javaweb.model.enums.OrderStatus;
import hr.algebra.jbernardic.javaweb.model.enums.PaymentMethod;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final OrderService orderService;
    private final CartService cartService;

    public void placeOrder(User user, PaymentMethod paymentMethod, OrderStatus status, HttpSession session) {
        var cartItems = cartService.getCartItems(session);
        if (cartItems.isEmpty()) throw new IllegalStateException("Cart is empty");

        var order = new Order();
        order.setUser(user);
        order.setPaymentMethod(paymentMethod);
        order.setStatus(status);
        order.setCreatedAt(LocalDateTime.now());

        List<OrderItem> orderItems = cartItems.stream().map(cartItem -> {
            var item = new OrderItem();
            item.setOrder(order);
            var product = new Product();
            product.setId(cartItem.getProductId());
            item.setProduct(product);
            item.setQuantity(cartItem.getQuantity());
            return item;
        }).toList();

        order.setItems(orderItems);
        orderService.save(order);
        cartService.clearCart(session);
    }
}
