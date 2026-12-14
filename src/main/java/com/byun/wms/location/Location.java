package com.byun.wms.location;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)

public class Location {
  
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true, length = 20)
  private String code;

  @Column(nullable = false, length = 5)
  private String zone;

  private int aisle;
  private int bay;
  private int shelfLevel;

  private int x;
  private int y;

  @Builder
  public Location(String code, String zone, int aisle, int bay, int shelfLevel, int x, int y) {
    this.code = code;
    this.zone = zone;
    this.aisle = aisle;
    this.bay = bay;
    this.shelfLevel = shelfLevel;
    this.x = x;
    this.y = y;
  }

}
