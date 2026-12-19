package com.byun.wms.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

  @Query("select o from Order o join fetch o.items i join fetch i.product where o.id = :id")
  Optional<Order> findByIdWithItems(@Param("id") Long id);
}
