package com.byun.wms.picking;

import com.byun.wms.global.init.SampleStockResetter;
import com.byun.wms.inventory.Inventory;
import com.byun.wms.inventory.InventoryRepository;
import com.byun.wms.order.OrderCreateRequest;
import com.byun.wms.order.OrderRepository;
import com.byun.wms.order.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PickingApiTest {

  private static final String SKU = "SKU-0007"; // 한 선반에만 있는 상품
  private static final String TWO_SHELF_SKU = "SKU-0001"; // 두 선반에 있는 상품

  @Autowired
  MockMvc mvc;
  @Autowired
  OrderService orderService;
  @Autowired
  OrderRepository orderRepository;
  @Autowired
  InventoryRepository inventoryRepository;
  @Autowired
  SampleStockResetter resetter;

  @BeforeEach
  void setUp() {
    orderRepository.deleteAll();
    inventoryRepository.resetAllQuantities(100);
  }

  @Test
  @DisplayName("주문을 만들고 피킹을 끝내면 재고가 줄고 완료 상태가 된다")
  void completeFlow() throws Exception {
    mvc.perform(post("/api/orders")
        .contentType(MediaType.APPLICATION_JSON)
        .content("""
            {"items": [{"sku": "SKU-0007", "quantity": 2}]}
            """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.status").value("RECEIVED"));
    Long id = orderRepository.findAll().getFirst().getId();

    mvc.perform(post("/api/orders/{id}/picking", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.stops[0].sku").value(SKU));
    mvc.perform(post("/api/orders/{id}/picking/complete", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("COMPLETED"));

    assertThat(quantities(SKU)).containsExactly(98);
  }

  @Test
  @DisplayName("한 상품이라도 재고가 부족하면 409를 주고 다른 상품 재고도 그대로 둔다")
  void notEnoughStock() throws Exception {
    Long id = orderService.create(new OrderCreateRequest(List.of(
        new OrderCreateRequest.Item(SKU, 1),
        new OrderCreateRequest.Item("SKU-0010", 101)))).id();

    mvc.perform(post("/api/orders/{id}/picking", id))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.message").value("재고가 부족합니다: SKU-0010"));

    assertThat(quantities(SKU)).containsExactly(100);
    mvc.perform(get("/api/orders/{id}", id))
        .andExpect(jsonPath("$.status").value("RECEIVED"));
  }

  @Test
  @DisplayName("같은 주문의 피킹을 동시에 5번 시작해도 한 번만 성공한다")
  void startOnlyOnce() throws Exception {
    Long id = createOrder(SKU, 2);

    List<Integer> statuses = startConcurrently(id, 5);

    assertThat(statuses).containsExactlyInAnyOrder(200, 409, 409, 409, 409);
    assertThat(quantities(SKU)).containsExactly(98);
  }

  @Test
  @DisplayName("피킹을 취소하면 뺐던 선반에 재고가 돌아오고 다시 시작할 수 있다")
  void cancel() throws Exception {
    Long id = createOrder(TWO_SHELF_SKU, 3);
    mvc.perform(post("/api/orders/{id}/picking", id)).andExpect(status().isOk());
    assertThat(quantities(TWO_SHELF_SKU)).containsExactlyInAnyOrder(97, 100);

    mvc.perform(post("/api/orders/{id}/picking/cancel", id))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("RECEIVED"));
    assertThat(quantities(TWO_SHELF_SKU)).containsExactly(100, 100);

    // 두 번 취소해도 재고가 더 늘어나지 않는다
    mvc.perform(post("/api/orders/{id}/picking/cancel", id)).andExpect(status().isConflict());
    assertThat(quantities(TWO_SHELF_SKU)).containsExactly(100, 100);

    mvc.perform(post("/api/orders/{id}/picking", id)).andExpect(status().isOk());
  }

  @Test
  @DisplayName("샘플 재고를 복구하면 피킹 중인 주문은 취소되고 수량이 처음으로 돌아간다")
  void resetSampleStock() throws Exception {
    Long completed = createOrder(SKU, 5);
    mvc.perform(post("/api/orders/{id}/picking", completed)).andExpect(status().isOk());
    mvc.perform(post("/api/orders/{id}/picking/complete", completed)).andExpect(status().isOk());
    Long picking = createOrder(SKU, 3);
    mvc.perform(post("/api/orders/{id}/picking", picking)).andExpect(status().isOk());
    assertThat(quantities(SKU)).containsExactly(92);

    resetter.reset();

    assertThat(quantities(SKU)).containsExactly(100);
    mvc.perform(get("/api/orders/{id}", picking)).andExpect(jsonPath("$.status").value("RECEIVED"));
    mvc.perform(get("/api/orders/{id}", completed)).andExpect(jsonPath("$.status").value("COMPLETED"));
  }

  private Long createOrder(String sku, int quantity) {
    return orderService.create(new OrderCreateRequest(
        List.of(new OrderCreateRequest.Item(sku, quantity)))).id();
  }

  private List<Integer> quantities(String sku) {
    return inventoryRepository.findBySkuWithDetails(sku).stream().map(Inventory::getQuantity).toList();
  }

  // 스레드를 모두 준비시킨 뒤 한꺼번에 요청을 보낸다
  private List<Integer> startConcurrently(Long orderId, int count) throws Exception {
    CountDownLatch ready = new CountDownLatch(count);
    CountDownLatch go = new CountDownLatch(1);
    try (ExecutorService pool = Executors.newFixedThreadPool(count)) {
      List<Future<Integer>> futures = new ArrayList<>();
      for (int i = 0; i < count; i++) {
        futures.add(pool.submit(() -> {
          ready.countDown();
          go.await();
          return mvc.perform(post("/api/orders/{id}/picking", orderId)).andReturn().getResponse().getStatus();
        }));
      }
      ready.await();
      go.countDown();

      List<Integer> statuses = new ArrayList<>();
      for (Future<Integer> future : futures) {
        statuses.add(future.get());
      }
      return statuses;
    }
  }
}
