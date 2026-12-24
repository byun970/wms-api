package com.byun.wms.picking;

import com.byun.wms.order.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor

public class PickingController {

  private final PickingService pickingService;

  @PostMapping("/{id}/picking")
  public PickingRouteResponse startPicking(@PathVariable Long id) {
    return pickingService.startPicking(id);
  }

  @PostMapping("/{id}/picking/complete")
  public OrderResponse completePicking(@PathVariable Long id) {
    return pickingService.completePicking(id);
  }

  @PostMapping("/{id}/picking/cancel")
  public OrderResponse cancelPicking(@PathVariable Long id) {
    return pickingService.cancelPicking(id);
  }
}