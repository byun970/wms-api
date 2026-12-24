package com.byun.wms.order;

import com.byun.wms.inventory.Inventory;
import com.byun.wms.product.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class OrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  // 피킹 중에 어느 선반의 재고를 뺐는지 기억한다. 피킹 전에는 null
  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "inventory_id")
  private Inventory inventory;

  @Column(nullable = false)
  private int quantity;

  OrderItem(Order order, Product product, int quantity) {
    this.order = order;
    this.product = product;
    this.quantity = quantity;
  }

  // 재고를 빼고, 어디서 뺐는지 기록한다
  public void allocate(Inventory inventory) {
    inventory.decrease(quantity);
    this.inventory = inventory;
  }

  // 뺐던 선반에 재고를 돌려놓는다
  void release() {
    if (inventory == null) {
      return; // 이 기능이 생기기 전에 피킹을 시작한 주문은 뺀 위치 기록이 없다
    }
    inventory.increase(quantity);
    this.inventory = null;
  }
}
