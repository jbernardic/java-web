package hr.algebra.jbernardic.javaweb.service;

import hr.algebra.jbernardic.javaweb.model.Order;
import hr.algebra.jbernardic.javaweb.model.enums.OrderStatus;
import hr.algebra.jbernardic.javaweb.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> findFiltered(Long categoryId, LocalDateTime from, LocalDateTime to) {
        return orderRepository.findFiltered(categoryId, from, to);
    }

    public Order save(Order order) {
        return orderRepository.save(order);
    }

    public void updateStatus(Long orderId, OrderStatus status) {
        var order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        orderRepository.save(order);
    }

    public BigDecimal calculateTotalPrice(Order order) {
        if (order.getItems() == null) return BigDecimal.ZERO;
        return order.getItems().stream()
                .map(i -> i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
