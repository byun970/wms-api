package com.byun.wms.product;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class Product {
  
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 20)
  private String sku;

  @Column(nullable = false, length = 100)
  private String name;

  @Builder
  public Product(String sku, String name) {
    this.sku = sku;
    this.name = name;
  }
}
