package hr.algebra.jbernardic.javaweb.service;

import hr.algebra.jbernardic.javaweb.model.CartItem;
import hr.algebra.jbernardic.javaweb.model.Product;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Service
public class CartService {

    private static final String CART_KEY = "cart";

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCart(HttpSession session) {
        var cart = (Map<Long, CartItem>) session.getAttribute(CART_KEY);
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute(CART_KEY, cart);
        }
        return cart;
    }

    public void addToCart(HttpSession session, Product product) {
        var cart = getCart(session);
        var existing = cart.get(product.getId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + 1);
        } else {
            cart.put(product.getId(), CartItem.from(product));
        }
    }

    public void removeFromCart(HttpSession session, Long productId) {
        getCart(session).remove(productId);
    }

    public void updateQuantity(HttpSession session, Long productId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(session, productId);
        } else {
            var item = getCart(session).get(productId);
            if (item != null) item.setQuantity(quantity);
        }
    }

    public Collection<CartItem> getCartItems(HttpSession session) {
        return getCart(session).values();
    }

    public BigDecimal getCartTotal(HttpSession session) {
        return getCart(session).values().stream()
                .map(CartItem::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCartCount(HttpSession session) {
        return getCart(session).values().stream().mapToInt(CartItem::getQuantity).sum();
    }

    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_KEY);
    }
}
