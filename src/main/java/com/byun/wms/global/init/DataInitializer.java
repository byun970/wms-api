package com.byun.wms.global.init;

import com.byun.wms.inventory.Inventory;
import com.byun.wms.inventory.InventoryRepository;
import com.byun.wms.location.Location;
import com.byun.wms.location.LocationRepository;
import com.byun.wms.product.Product;
import com.byun.wms.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

  private final LocationRepository locationRepository;
  private final ProductRepository productRepository;
  private final InventoryRepository inventoryRepository;

  static final int SAMPLE_QUANTITY = 100; // 샘플 재고 수량. 매일 이 값으로 되돌린다

  private static final String ZONE = "A";
  private static final int AISLES = 4; // 열 개수
  private static final int BAYS = 10; // 열마다 칸 개수
  private static final int LEVELS = 3; // 칸마다 단 개수

  @Override
  public void run(String... args) {
    initLocations();
    initProducts();
    initInventories();
  }

  private void initLocations() {
    if (locationRepository.count() > 0) {
      return; // 이미 데이터가 있으면 건너뜀
    }

    List<Location> locations = new ArrayList<>();
    for (int aisle = 1; aisle <= AISLES; aisle++) {
      for (int bay = 1; bay <= BAYS; bay++) {
        for (int level = 1; level <= LEVELS; level++) {
          String code = String.format("%s-%02d-%02d-%d", ZONE, aisle, bay, level);
          locations.add(Location.builder()
              .code(code)
              .zone(ZONE)
              .aisle(aisle)
              .bay(bay)
              .shelfLevel(level)
              .x(aisle * 2)
              .y(bay)
              .build());
        }
      }
    }
    locationRepository.saveAll(locations);
  }

  private void initProducts() {
    if (productRepository.count() > 0) {
      return; // 이미 데이터가 있으면 건너뜀
    }

    String[] names = {
        "생수 2L", "바나나 1송이", "우유 1L", "계란 10구", "두부 300g",
        "양파 1.5kg", "감자 1kg", "사과 4입", "식빵", "요거트 4입",
        "참치캔 3입", "즉석밥 6입", "라면 5입", "김 10봉", "올리브유 500ml",
        "냉동만두 1kg", "닭가슴살 1kg", "휴지 30롤", "키친타월 6롤", "주방세제"
    };

    List<Product> products = new ArrayList<>();
    for (int i = 0; i < names.length; i++) {
      String sku = String.format("SKU-%04d", i + 1); // SKU-0001 ~ SKU-0020
      products.add(Product.builder()
          .sku(sku)
          .name(names[i])
          .build());
    }
    productRepository.saveAll(products);
  }

  private void initInventories() {
    if (inventoryRepository.count() > 0) {
      return;
    }

    List<Location> locations = new ArrayList<>(locationRepository.findAll());
    List<Product> products = productRepository.findAll();

    Random random = new Random(42); // 시드 고정: 실행할 때마다 같은 배치가 나옴
    Collections.shuffle(locations, random); // 선반 순서를 섞음

    List<Inventory> inventories = new ArrayList<>();
    for (int i = 0; i < products.size(); i++) {
      // 상품 i → 섞인 선반의 i번째 칸
      inventories.add(Inventory.builder()
          .product(products.get(i))
          .location(locations.get(i))
          .quantity(SAMPLE_QUANTITY)
          .build());

      // 앞 5개 상품은 한 칸 더
      if (i < 5) {
        inventories.add(Inventory.builder()
            .product(products.get(i))
            .location(locations.get(products.size() + i)) // 20번째 이후 칸이라 안 겹침
            .quantity(SAMPLE_QUANTITY)
            .build());
      }
    }
    inventoryRepository.saveAll(inventories);
  }
}