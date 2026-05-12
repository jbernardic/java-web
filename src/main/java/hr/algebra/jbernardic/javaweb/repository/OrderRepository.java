package hr.algebra.jbernardic.javaweb.repository;

import hr.algebra.jbernardic.javaweb.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("""
            SELECT DISTINCT o FROM Order o LEFT JOIN o.items i
            WHERE (:categoryId IS NULL OR i.product.category.id = :categoryId)
              AND (:from IS NULL OR o.createdAt >= :from)
              AND (:to IS NULL OR o.createdAt <= :to)
            ORDER BY o.createdAt DESC
            """)
    List<Order> findFiltered(@Param("categoryId") Long categoryId,
                             @Param("from") LocalDateTime from,
                             @Param("to") LocalDateTime to);
}
