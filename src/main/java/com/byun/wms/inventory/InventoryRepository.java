package com.byun.wms.inventory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

  @Query("select i from Inventory i join fetch i.product join fetch i.location")
  List<Inventory> findAllWithDetails();

  @Query("select i from Inventory i join fetch i.product p join fetch i.location where p.sku = :sku")
  List<Inventory> findBySkuWithDetails(@Param("sku") String sku);

  // 피킹 시작·취소용: 조회한 재고를 커밋할 때까지 잠근다. id 순서로 잠가 교착 상태를 줄인다.
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from Inventory i join fetch i.location where i.product.id in :productIds order by i.id")
  List<Inventory> findAllByProductIdsWithLocation(@Param("productIds") List<Long> productIds);

  @Transactional
  @Modifying
  @Query("update Inventory i set i.quantity = :quantity")
  int resetAllQuantities(@Param("quantity") int quantity);
}
