package com.byun.wms.product;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor

public class ProductController {
  
  private final ProductService productService;

  @GetMapping
  public List<ProductResponse> findAll() {
    return productService.findAll();
  }

  @GetMapping("/{sku}")
  public ProductResponse findBySku(@PathVariable String sku) {
    return productService.findBySku(sku);
  }
}
