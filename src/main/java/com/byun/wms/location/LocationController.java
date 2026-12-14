package com.byun.wms.location;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
@RequiredArgsConstructor

public class LocationController {
  
  private final LocationService locationService;

  @GetMapping
  public List<LocationResponse> findAll() {
    return locationService.findAll();
  }

  @GetMapping("/{code}")
  public LocationResponse findByCode(@PathVariable String code) {
    return locationService.findByCode(code);
  }
}
