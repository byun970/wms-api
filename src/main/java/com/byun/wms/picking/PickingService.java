package com.byun.wms.picking;

import com.byun.wms.inventory.Inventory;
import com.byun.wms.inventory.InventoryRepository;
import com.byun.wms.order.Order;
import com.byun.wms.order.OrderItem;
import com.byun.wms.order.OrderRepository;
import com.byun.wms.order.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PickingService {

  private final OrderRepository orderRepository;
  private final InventoryRepository inventoryRepository;
  private final RouteOptimizer routeOptimizer;

  @Transactional
  public PickingRouteResponse startPicking(Long orderId) {
    Order order = orderRepository.findByIdWithItems(orderId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다: " + orderId));

    order.startPicking();

    List<Long> productIds = order.getItems().stream()
        .map(i -> i.getProduct().getId())
        .toList();

    // 상품 id -> 그 상품이 있는 재고 목록 (쿼리 1번)
    Map<Long, List<Inventory>> stockMap = inventoryRepository.findAllByProductIdsWithLocation(productIds).stream()
        .collect(Collectors.groupingBy(inv -> inv.getProduct().getId()));

    List<PickTask> tasks = new ArrayList<>();
    for (OrderItem item : order.getItems()) {
      Inventory inventory = stockMap.getOrDefault(item.getProduct().getId(), List.of()).stream()
          .filter(inv -> inv.getQuantity() >= item.getQuantity())
          .findFirst()
          .orElseThrow(
              () -> new ResponseStatusException(HttpStatus.CONFLICT, "재고가 부족합니다: " + item.getProduct().getSku()));

      inventory.decrease(item.getQuantity());
      tasks.add(PickTask.of(inventory, item));
    }

    List<PickTask> route = routeOptimizer.optimize(tasks);

    return PickingRouteResponse.of(order, route, routeOptimizer.totalDistance(route),
        routeOptimizer.totalDistance(tasks));
  }

  @Transactional
  public OrderResponse completePicking(Long orderId) {
    Order order = orderRepository.findByIdWithItems(orderId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다: " + orderId));

    order.completePicking();
    return OrderResponse.from(order);
  }
}
