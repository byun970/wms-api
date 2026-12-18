package com.byun.wms.inventory;

public record InventoryResponse(
    Long id,
    String sku,
    String productName,
    String locationCode,
    int x,
    int y,
    int quantity) {
  public static InventoryResponse from(Inventory inventory) {
    return new InventoryResponse(
        inventory.getId(),
        inventory.getProduct().getSku(),
        inventory.getProduct().getName(),
        inventory.getLocation().getCode(),
        inventory.getLocation().getX(),
        inventory.getLocation().getY(),
        inventory.getQuantity());
  }
}
