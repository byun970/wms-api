package com.byun.wms.inventory;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryService {

  private final InventoryRepository inventoryRepository;

  public List<InventoryResponse> findAll() {
    return inventoryRepository.findAllWithDetails().stream()
        .map(InventoryResponse::from)
        .toList();
  }

  public List<InventoryResponse> findBySku(String sku) {
    return inventoryRepository.findBySkuWithDetails(sku).stream()
        .map(InventoryResponse::from)
        .toList();
  }
}