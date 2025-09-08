package com.example.ordermanagement.controller;

import com.example.ordermanagement.dto.CreateOrderRequest;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderItem;
import com.example.ordermanagement.repo.CustomerRepository;
import com.example.ordermanagement.repo.OrderFinalizationJobRepository;
import com.example.ordermanagement.repo.OrderRepository;
import com.example.ordermanagement.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/orders")
public class OrderController {
  private final OrderService orderService;
  private final OrderRepository orderRepository;
  private final OrderFinalizationJobRepository jobRepository;

  public OrderController(OrderService orderService, OrderRepository orderRepository, OrderFinalizationJobRepository jobRepository) {
    this.orderService = orderService;
    this.orderRepository = orderRepository;
    this.jobRepository = jobRepository;
  }

  @PostMapping
  public ResponseEntity<?> createOrder(@RequestBody CreateOrderRequest req) {
    try {
      Order o = orderService.createOrder(req);
      return ResponseEntity.status(201).body(o);
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest().body(e.getMessage());
    }
  }

  @GetMapping("/{id}")
  public ResponseEntity<?> getOrder(@PathVariable Long id) {
    Optional<Order> o = orderRepository.findById(id);
    if (o.isEmpty() || Boolean.TRUE.equals(o.get().getSoftDeleted())) return ResponseEntity.notFound().build();
    return ResponseEntity.ok(o.get());
  }

  @PostMapping("/{id}/status")
  public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
    return orderService.updateStatus(id, status) ? ResponseEntity.ok().build() : ResponseEntity.status(409).body("cannot update");
  }

  @GetMapping("/{id}/total")
  public ResponseEntity<?> getTotal(@PathVariable Long id) {
    Optional<Order> o = orderRepository.findById(id);
    if (o.isEmpty()) return ResponseEntity.notFound().build();
    if (!"CONFIRMED".equals(o.get().getStatus())) return ResponseEntity.status(409).body("order not confirmed yet");
    return ResponseEntity.ok(o.get().getTotalValue());
  }
}
