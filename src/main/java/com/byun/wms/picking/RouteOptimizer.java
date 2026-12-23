package com.byun.wms.picking;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class RouteOptimizer {

  private static final int START_X = 0; // 출발점
  private static final int START_Y = 0;
  private static final int END_Y = 11;

  // 주문 순서, 최근접 이웃, ㄹ자 중 가장 짧은 경로를 고른다
  public List<PickTask> optimize(List<PickTask> tasks) {
    return Stream.of(tasks, nearest(tasks), sShape(tasks))
        .min(Comparator.comparingInt(this::totalDistance))
        .orElseThrow();
  }

  // ㄹ자: 첫 통로는 내려가고, 다음 통로는 올라온다
  private List<PickTask> sShape(List<PickTask> tasks) {
    Map<Integer, List<PickTask>> aisles = tasks.stream()
        .collect(Collectors.groupingBy(PickTask::x, TreeMap::new, Collectors.toList()));
    Comparator<PickTask> byY = Comparator.comparingInt(PickTask::y);
    List<PickTask> route = new ArrayList<>();
    boolean down = true;
    for (List<PickTask> aisle : aisles.values()) {
      route.addAll(aisle.stream().sorted(down ? byY : byY.reversed()).toList());
      down = !down;
    }
    return route;
  }

  // 최근접 이웃: 현재 위치에서 가장 가까운 곳을 하나씩 골라 간다.
  private List<PickTask> nearest(List<PickTask> tasks) {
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

  int distance(int x1, int y1, int x2, int y2) {
    if (x1 == x2) {
      return Math.abs(y1 - y2); // 같은 통로면 직진
    }
    int viaTop = y1 + y2;
    int viaBottom = (END_Y - y1) + (END_Y - y2);
    return Math.abs(x1 - x2) + Math.min(viaTop, viaBottom);
  }
}
