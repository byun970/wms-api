package com.byun.wms.picking;

import com.byun.wms.inventory.Inventory;
import com.byun.wms.order.OrderItem;

public record PickTask(String locationCode, int x, int y, String sku, String productName, int quantity) {

  public static PickTask of(Inventory inventory, OrderItem item) {
    return new PickTask(
        inventory.getLocation().getCode(),
        inventory.getLocation().getX(),
        inventory.getLocation().getY(),
        item.getProduct().getSku(),
        item.getProduct().getName(),
        item.getQuantity());
  }
}