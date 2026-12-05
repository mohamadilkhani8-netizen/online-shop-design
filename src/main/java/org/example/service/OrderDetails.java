package org.example.service;

import java.util.UUID;
import org.example.model.entity.Order;

/** Read an order visible to its owner or to an administrator. */
@FunctionalInterface
public interface OrderDetails {
    Order getOrderDetails(UUID requesterId, UUID orderId);
}
