package com.ecommerce.monolith.order;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequest(Long customerId, List<OrderItemRequest> items) {

    public record OrderItemRequest(Long productId, int quantity, BigDecimal unitPrice) {
    }
}
