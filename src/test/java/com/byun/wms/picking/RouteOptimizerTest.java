package com.byun.wms.picking;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RouteOptimizerTest {

  private final RouteOptimizer optimizer = new RouteOptimizer();

  // 위치만 중요하니 나머지는 아무 값이나 넣는다
  private PickTask at(int x, int y) {
    return new PickTask("loc", x, y, "sku", "상품", 1);
  }

  @Test
  @DisplayName("같은 통로면 직선 거리로 계산한다")
  void sameAisle() {
    assertThat(optimizer.distance(2, 3, 2, 8)).isEqualTo(5);
  }

  @Test
  @DisplayName("다른 통로면 가까운 통로 끝으로 돌아간다")
  void differentAisle() {
    // 가로 4 + 아래로 돌기 (5 + 3) = 12
    assertThat(optimizer.distance(2, 6, 6, 8)).isEqualTo(12);
  }

  @Test
  @DisplayName("ㄹ자가 가장 짧으면 ㄹ자를 고른다: 58 -> 46")
  void choosesSShape() {
    List<PickTask> tasks = List.of(
        at(2, 7), at(6, 8), at(8, 6), at(6, 1), at(4, 3), at(4, 10), at(6, 8));

    assertThat(optimizer.totalDistance(tasks)).isEqualTo(58);
    assertThat(optimizer.totalDistance(optimizer.optimize(tasks))).isEqualTo(46);
  }

  @Test
  @DisplayName("최근접 이웃이 더 짧으면 최근접 이웃을 고른다")
  void choosesNearest() {
    List<PickTask> tasks = List.of(
        at(2, 7), at(6, 8), at(8, 6), at(4, 6), at(4, 3), at(4, 10), at(6, 8));

    assertThat(optimizer.totalDistance(optimizer.optimize(tasks))).isEqualTo(45);
  }
}