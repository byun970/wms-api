package com.byun.wms.picking;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class RouteOptimizer {

  private static final int START_X = 0; // 출발점
  private static final int START_Y = 0;

  // 최근접 이웃: 현재 위치에서 가장 가까운 곳을 하나씩 골라 간다.
  public List<PickTask> optimize(List<PickTask> tasks) {
    List<PickTask> remaining = new ArrayList<>(tasks);
    List<PickTask> route = new ArrayList<>();
    int curX = START_X;
    int curY = START_Y;

    while (!remaining.isEmpty()) {
      int nearestIdx = 0;
      for (int i = 1; i < remaining.size(); i++) {
        PickTask t = remaining.get(i);
        PickTask best = remaining.get(nearestIdx);
        if (distance(curX, curY, t.x(), t.y()) < distance(curX, curY, best.x(), best.y())) {
          nearestIdx = i;
        }
      }
      PickTask next = remaining.remove(nearestIdx);
      route.add(next);
      curX = next.x();
      curY = next.y();
    }
    return route;
  }

  // 출발점부터 주어진 순서대로 돌았을 때 총 이동 거리
  public int totalDistance(List<PickTask> route) {
    int total = 0;
    int curX = START_X;
    int curY = START_Y;
    for (PickTask t : route) {
      total += distance(curX, curY, t.x(), t.y());
      curX = t.x();
      curY = t.y();
    }
    return total;
  }

  // v1: 맨해튼 거리
  int distance(int x1, int y1, int x2, int y2) {
    return Math.abs(x1 - x2) + Math.abs(y1 - y2);
  }
}
