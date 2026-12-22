# WMS API: 창고 피킹 내비게이션

주문이 들어오면 창고에서 **어떤 순서로 물건을 집어야 덜 걷는지** 알려주는 물류관리 백엔드입니다.

> 개인 프로젝트 · 2026.12 ~ 개발 중

## 만든 이유

물류센터에서 일하면서, 같은 주문이라도 물건을 집는 순서에 따라 걷는 거리가 크게 달라진다는 걸 느꼈습니다.
작업자가 내비게이션처럼 안내만 따라가면 되는 시스템을 직접 만들어 보고 싶어 시작했습니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot, Spring Data JPA, Bean Validation |
| Database | MySQL |
| Build | Gradle |

## 주요 기능

- **피킹 경로 추천**: 주문 상품의 위치를 찾아 이동 순서를 정하고, 최적화 전후 거리를 함께 반환
- **주문 생성·조회**: 여러 상품을 한 주문으로 접수, 요청값 검증
- **재고·상품·로케이션 조회**: SKU나 위치 코드로 조회
- **공통 에러 응답**: 모든 에러를 같은 JSON 형식(`status`, `message`)으로 반환

## API

| Method | URL | 설명 |
|---|---|---|
| GET | `/api/locations` | 로케이션 전체 조회 |
| GET | `/api/locations/{code}` | 로케이션 단건 조회 |
| GET | `/api/products` | 상품 전체 조회 |
| GET | `/api/products/{sku}` | 상품 단건 조회 |
| GET | `/api/inventories` | 재고 전체 조회 |
| GET | `/api/inventories?sku={sku}` | 상품별 재고 조회 |
| POST | `/api/orders` | 주문 생성 |
| GET | `/api/orders/{id}` | 주문 조회 |
| POST | `/api/orders/{id}/picking` | 피킹 시작, 추천 경로 반환 |

**주문 생성 요청 예시**

```json
{
  "items": [
    { "sku": "SKU-0001", "quantity": 2 },
    { "sku": "SKU-0007", "quantity": 1 },
    { "sku": "SKU-0013", "quantity": 3 }
  ]
}
```

**피킹 시작 응답 필드**

| 필드 | 설명 |
|---|---|
| `totalDistance` | 추천 경로의 총 이동 거리 |
| `unoptimizedDistance` | 주문에 적힌 순서대로 돌 때의 이동 거리 |
| `stops` | 방문 순서대로 정렬된 위치, 상품, 수량 목록 |

## 피킹 경로 계산 방식

1. 주문 상품마다 수량이 충분한 재고 위치를 찾습니다. 없으면 `409`를 반환합니다.
2. 출발점 (0, 0)에서 가장 가까운 위치를 고릅니다.
3. 그 위치에서 다시 가장 가까운 곳을 고르는 과정을 반복합니다. (최근접 이웃 알고리즘)

거리는 가로와 세로 이동량을 더한 맨해튼 거리로 계산합니다.
최근접 이웃은 구현이 단순하고 빠르지만 항상 최단 경로를 보장하지는 않습니다. 그래서 응답에 최적화 전 거리를 함께 담아 효과를 비교할 수 있게 했습니다.

## 문제 해결: 재고 조회 N+1

- **문제**: 재고 목록을 한 번 조회하는데 쿼리가 46번 실행됐습니다.
- **원인**: 재고 25건을 조회한 뒤, 지연 로딩된 상품 20건과 로케이션 25건을 하나씩 추가로 조회하고 있었습니다. (1 + 20 + 25)
- **해결**: JPQL `join fetch`로 재고, 상품, 로케이션을 한 번에 조회했습니다.
- **결과**: 쿼리 46번 → 1번

## 데이터 구조

- `Product`: 상품 (SKU, 이름)
- `Location`: 선반 위치 (구역, 열, 칸, 단, 좌표)
- `Inventory`: 어떤 상품이 어느 위치에 몇 개 있는지
- `Order` 1 : N `OrderItem`: 주문과 주문 상품

주문 상태는 `RECEIVED`(접수)에서 피킹을 시작하면 `PICKING`(피킹 중)으로 바뀝니다. 이미 피킹 중인 주문을 다시 시작하면 `409`를 반환합니다.

## 실행 방법

**필요한 것**: Java 21, MySQL

1. 저장소를 받습니다.

   ```bash
   git clone https://github.com/byun970/wms-api.git
   cd wms-api
   ```

2. `src/main/resources/application-secret.yaml` 파일을 만들고 MySQL root 비밀번호를 적습니다.

   ```yaml
   spring:
     datasource:
       password: 본인_MySQL_비밀번호
   ```

3. 실행합니다. Windows에서는 `gradlew.bat bootRun`을 사용합니다.

   ```bash
   ./gradlew bootRun
   ```

`wms` 데이터베이스와 샘플 데이터(로케이션 120개, 상품 20개, 재고 25건)는 처음 실행할 때 자동으로 만들어집니다.

## 앞으로 할 일

- [ ] 피킹 완료 처리와 재고 차감
- [ ] 한 주문에 같은 상품이 여러 줄로 들어올 때 수량을 합쳐 재고 확인
- [ ] 선반과 통로 구조를 반영한 거리 계산
- [ ] 경로 계산, 주문 테스트 코드
- [ ] 작업자용 모바일 웹 화면
- [ ] Docker로 Linux 서버에 배포
