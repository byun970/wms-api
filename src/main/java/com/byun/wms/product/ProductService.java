package com.byun.wms.product;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class ProductService {
  
  private final ProductRepository productRepository;

  public List<ProductResponse> findAll() {
    return productRepository.findAll().stream()
            .map(ProductResponse::from)
            .toList();
  }

  public ProductResponse findBySku(String sku) {
    Product product = productRepository.findBySku(sku)
              .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다: " + sku
              ));
    return ProductResponse.from(product);
  }
}
