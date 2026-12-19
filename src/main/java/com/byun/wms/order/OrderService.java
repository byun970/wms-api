package com.byun.wms.order;

import com.byun.wms.product.Product;
import com.byun.wms.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)

public class OrderService {

  private static final DateTimeFormatter ORDER_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

  private final OrderRepository orderRepository;
  private final ProductRepository productRepository;

  @Transactional
  public OrderResponse create(OrderCreateRequest request) {
    List<String> skus = request.items().stream()
        .map(OrderCreateRequest.Item::sku)
        .toList();

    // SKU 목록으로 한 번에 조회 → sku를 key로 하는 Map
    Map<String, Product> productMap = productRepository.findAllBySkuIn(skus).stream()
        .collect(Collectors.toMap(Product::getSku, p -> p));

    Order order = new Order("ORD-" + LocalDateTime.now().format(ORDER_NO_FORMAT));

    for (OrderCreateRequest.Item item : request.items()) {
      Product product = productMap.get(item.sku());
      if (product == null) {
        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND, "상품을 찾을 수 없습니다: " + item.sku());
      }
      order.addItem(product, item.quantity());
    }

    orderRepository.save(order);
    return OrderResponse.from(order);
  }

  public OrderResponse findById(Long id) {
    Order order = orderRepository.findByIdWithItems(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "주문을 찾을 수 없습니다: " + id));
    return OrderResponse.from(order);
  }
}
