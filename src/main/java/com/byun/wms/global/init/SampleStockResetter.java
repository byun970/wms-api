package com.byun.wms.global.init;

import com.byun.wms.inventory.InventoryRepository;
import com.byun.wms.order.OrderRepository;
import com.byun.wms.order.OrderStatus;
import com.byun.wms.picking.PickingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

// 공개 데모의 재고가 바닥나지 않도록 매일 새벽 4시에 처음 수량으로 되돌린다
@Slf4j
@Component
@RequiredArgsConstructor
public class SampleStockResetter {

  private final OrderRepository orderRepository;
  private final InventoryRepository inventoryRepository;
  private final PickingService pickingService;

  @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Seoul")
  public void reset() {
    // 피킹하다 만 주문을 먼저 취소한다. 남겨 두면 나중에 취소될 때 재고가 100개를 넘는다
    List<Long> pickingIds = orderRepository.findIdsByStatus(OrderStatus.PICKING);
    for (Long id : pickingIds) {
      try {
        pickingService.cancelPicking(id);
      } catch (IllegalStateException e) {
        log.info("그사이 완료된 주문이라 건너뜀: {}", id);
      }
    }

    int count = inventoryRepository.resetAllQuantities(DataInitializer.SAMPLE_QUANTITY);
    log.info("샘플 재고 복구: 피킹 중이던 주문 {}건, 되돌린 재고 {}건", pickingIds.size(), count);
  }
}
