package com.byun.wms.picking;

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
}
