package com.example.ordermanagement.service;

import com.example.ordermanagement.model.Order;
import com.example.ordermanagement.model.OrderFinalizationJob;
import com.example.ordermanagement.repo.OrderFinalizationJobRepository;
import com.example.ordermanagement.repo.OrderRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class OrderFinalizer {

  private final OrderFinalizationJobRepository jobRepository;
  private final OrderRepository orderRepository;

  public OrderFinalizer(OrderFinalizationJobRepository jobRepository, OrderRepository orderRepository) {
    this.jobRepository = jobRepository;
    this.orderRepository = orderRepository;
  }

  @Scheduled(fixedDelay = 3000)
  public void processPendingJobs() {
    List<OrderFinalizationJob> jobs = jobRepository.findByProcessedFalse();
    for (OrderFinalizationJob job : jobs) {
      try {
        finalizeJob(job.getId());
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }

  @Transactional
  public void finalizeJob(Long jobId) {
    OrderFinalizationJob job = jobRepository.findById(jobId).orElseThrow();
    if (Boolean.TRUE.equals(job.getProcessed())) {
      return;
    }

    Optional<Order> orderOpt = orderRepository.findByIdForUpdate(job.getOrderId());
    if (orderOpt.isEmpty()) {
      job.setProcessed(true);
      job.setProcessedAt(LocalDateTime.now());
      jobRepository.save(job);
      return;
    }

    Order order = orderOpt.get();
    if (!"PENDING".equals(order.getStatus())) {
      job.setProcessed(true);
      job.setProcessedAt(LocalDateTime.now());
      jobRepository.save(job);
      return;
    }

    BigDecimal total = order.getItems().stream()
            .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    order.setTotalValue(total);
    order.setStatus("CONFIRMED");
    orderRepository.save(order);

    job.setProcessed(true);
    job.setProcessedAt(LocalDateTime.now());
    jobRepository.save(job);
  }
}
