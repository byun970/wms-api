package com.byun.wms.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderCreateRequest(
    @NotEmpty(message = "주문 항목이 비어 있습니다.") List<@Valid Item> items) {
  public record Item(
      @NotBlank(message = "SKU는 필수입니다.") String sku,
      @Min(value = 1, message = "수량은 1 이상이어야 합니다.") int quantity) {

  }
}
