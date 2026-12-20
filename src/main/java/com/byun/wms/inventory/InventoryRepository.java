package com.byun.wms.inventory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

  @Query("select i from Inventory i join fetch i.product join fetch i.location")
  List<Inventory> findAllWithDetails();

  @Query("select i from Inventory i join fetch i.product p join fetch i.location where p.sku = :sku")
  List<Inventory> findBySkuWithDetails(@Param("sku") String sku);

  @Query("select i from Inventory i join fetch i.location where i.product.id in :productIds")
  List<Inventory> findAllByProductIdsWithLocation(@Param("productIds") List<Long> productIds);
}