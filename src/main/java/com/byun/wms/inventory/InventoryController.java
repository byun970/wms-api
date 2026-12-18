package com.byun.wms.inventory;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventories")
@RequiredArgsConstructor

public class InventoryController {

  private final InventoryService inventoryService;

  @GetMapping
  public List<InventoryResponse> find(@RequestParam(required = false) String sku) {
    if (sku != null) {
      return inventoryService.findBySku(sku);
    }
    return inventoryService.findAll();
  }

}
