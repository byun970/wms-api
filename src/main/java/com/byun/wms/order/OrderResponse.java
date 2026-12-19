package com.byun.wms.order;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long id,
    String orderNo,
    OrderStatus status,
    LocalDateTime createdAt,
    List<Item> items) {

  public record Item(String sku, String productName, int quantity) {
  }

  public static OrderResponse from(Order order) {
    List<Item> items = order.getItems().stream()
        .map(i -> new Item(
            i.getProduct().getSku(),
            i.getProduct().getName(),
            i.getQuantity()))
        .toList();
    return new OrderResponse(
        order.getId(), order.getOrderNo(), order.getStatus(),
        order.getCreatedAt(), items);
  }
}