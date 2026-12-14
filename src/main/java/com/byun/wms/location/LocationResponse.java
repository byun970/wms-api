package com.byun.wms.location;

public record LocationResponse (
  Long id,
  String code,
  String zone,
  int aisle,
  int bay,
  int shelfLevel,
  int x,
  int y
) {
  public static LocationResponse from(Location location) {
    return new LocationResponse(
      location.getId(),
      location.getCode(),
      location.getZone(),
      location.getAisle(),
      location.getBay(),
      location.getShelfLevel(),
      location.getX(),
      location.getY()
    );
  }
}
