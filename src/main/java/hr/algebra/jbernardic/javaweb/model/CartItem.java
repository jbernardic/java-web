package hr.algebra.jbernardic.javaweb.model;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {

    private Long productId;
    private String productName;
    private BigDecimal price;
    private int quantity;

    public BigDecimal getTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    public static CartItem from(Product p) {
        return new CartItem(p.getId(), p.getName(), p.getPrice(), 1);
    }
}
