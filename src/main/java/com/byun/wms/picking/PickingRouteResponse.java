package com.byun.wms.picking;

import com.byun.wms.order.Order;
import com.byun.wms.order.OrderStatus;

import java.util.ArrayList;
import java.util.List;

public record PickingRouteResponse(
    Long orderId,
    String orderNo,
    OrderStatus status,
    int totalDistance, // 최적화 경로 거리
    int unoptimizedDistance, // 주문 순서대로 돌 때 거리
    List<Stop> stops) {

  public record Stop(int seq, String locationCode, int x, int y, String sku, String productName, int quantity) {
  }

  public static PickingRouteResponse of(Order order, List<PickTask> route, int totalDistance, int unoptimizedDistance) {
    List<Stop> stops = new ArrayList<>();
    for (int i = 0; i < route.size(); i++) {
      PickTask t = route.get(i);
      stops.add(new Stop(i + 1, t.locationCode(), t.x(), t.y(), t.sku(), t.productName(), t.quantity()));
    }
    return new PickingRouteResponse(
        order.getId(), order.getOrderNo(), order.getStatus(), totalDistance, unoptimizedDistance, stops);
  }
}
