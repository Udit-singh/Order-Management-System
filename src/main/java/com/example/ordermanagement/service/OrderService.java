package com.example.ordermanagement.service;

import com.example.ordermanagement.dto.CreateOrderRequest;
import com.example.ordermanagement.model.Customer;
import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderFinalizationJob;
import com.example.ordermanagement.model.OrderItem;
import com.example.ordermanagement.repo.CustomerRepository;
import com.example.ordermanagement.repo.OrderFinalizationJobRepository;
import com.example.ordermanagement.repo.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderService {

  private final OrderRepository orderRepository;
  private final CustomerRepository customerRepository;
  private final OrderFinalizationJobRepository jobRepository;

  public OrderService(
          OrderRepository orderRepository,
          CustomerRepository customerRepository,
          OrderFinalizationJobRepository jobRepository) {
    this.orderRepository = orderRepository;
    this.customerRepository = customerRepository;
    this.jobRepository = jobRepository;
  }

  @Transactional
  public Order createOrder(CreateOrderRequest request) {
    if (request.customerId == null || request.items == null || request.items.isEmpty()) {
      throw new IllegalArgumentException("customerId and items required");
    }

    Customer customer = customerRepository
            .findById(request.customerId)
            .orElseThrow(() -> new IllegalArgumentException("customer not found"));

    Order order = new Order();
    order.setCustomer(customer);

    for (CreateOrderRequest.Item item : request.items) {
      if (item.price == null || item.quantity == null || item.quantity <= 0) {
        throw new IllegalArgumentException("invalid item");
      }
      OrderItem orderItem = new OrderItem();
      orderItem.setOrder(order);
      orderItem.setProductName(item.productName);
      orderItem.setPrice(item.price);
      orderItem.setQuantity(item.quantity);
      order.getItems().add(orderItem);
    }

    Order savedOrder = orderRepository.save(order);

    OrderFinalizationJob job = new OrderFinalizationJob();
    job.setOrderId(savedOrder.getId());
    jobRepository.save(job);

    return savedOrder;
  }

  public boolean updateStatus(Long id, String status) {
    Optional<Order> optionalOrder = orderRepository.findById(id);
    if (optionalOrder.isEmpty()) return false;

    Order order = optionalOrder.get();
    // allow simple transitions
    order.setStatus(status);
    orderRepository.save(order);
    return true;
  }
}
