package com.byun.wms.order;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

  @Query("select o from Order o join fetch o.items i join fetch i.product where o.id = :id")
  Optional<Order> findByIdWithItems(@Param("id") Long id);

  // 주문 상태를 바꾸기 전에 주문 한 줄만 잠근다. 같은 주문에 요청이 겹치면 뒤 요청은 앞 요청이 끝날 때까지 기다린다.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from Order o where o.id = :id")
  Optional<Order> findByIdForUpdate(@Param("id") Long id);

  @Query("select o.id from Order o where o.status = :status")
  List<Long> findIdsByStatus(@Param("status") OrderStatus status);
}
