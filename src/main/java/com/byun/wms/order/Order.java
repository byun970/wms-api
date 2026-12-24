package com.byun.wms.order;

import com.byun.wms.product.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 30)
  private String orderNo;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private OrderStatus status;

  @Column(nullable = false)
  private LocalDateTime createdAt;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> items = new ArrayList<>();

  public Order(String orderNo) {
    this.orderNo = orderNo;
    this.status = OrderStatus.RECEIVED;
    this.createdAt = LocalDateTime.now();
  }

  public void addItem(Product product, int quantity) {
    items.add(new OrderItem(this, product, quantity));
  }

  public void startPicking() {
    if (status != OrderStatus.RECEIVED) {
      throw new IllegalStateException("피킹을 시작할 수 없는 상태입니다: " + status);
    }
    this.status = OrderStatus.PICKING;
  }

  public void completePicking() {
    if (status != OrderStatus.PICKING) {
      throw new IllegalStateException("피킹 중인 주문이 아닙니다: " + status);
    }
    this.status = OrderStatus.COMPLETED;
  }

  // 재고를 돌려놓고 접수 상태로 되돌린다. 다시 피킹을 시작할 수 있다
  public void cancelPicking() {
    if (status != OrderStatus.PICKING) {
      throw new IllegalStateException("피킹 중인 주문이 아닙니다: " + status);
    }
    items.forEach(OrderItem::release);
    this.status = OrderStatus.RECEIVED;
  }
}
