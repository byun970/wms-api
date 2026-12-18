package com.byun.wms.product;

public record ProductResponse (
  Long id,
  String sku,
  String name
) {
  public static ProductResponse from(Product product) {
    return new ProductResponse(
      product.getId(),
      product.getSku(),
      product.getName()
    );
  }
}
