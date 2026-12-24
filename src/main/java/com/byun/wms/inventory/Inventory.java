package com.byun.wms.inventory;

import com.byun.wms.location.Location;
import com.byun.wms.product.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(uniqueConstraints = {
    @UniqueConstraint(columnNames = { "product_id", "location_id" })
})
public class Inventory {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "location_id", nullable = false)
  private Location location;

  @Column(nullable = false)
  private int quantity;

  @Builder
  public Inventory(Product product, Location location, int quantity) {
    this.product = product;
    this.location = location;
    this.quantity = quantity;
  }

  public void decrease(int amount) {
    if (quantity < amount) {
      throw new IllegalStateException("재고가 부족합니다.");
    }
    this.quantity -= amount;
  }

  public void increase(int amount) {
    this.quantity += amount;
  }
}
