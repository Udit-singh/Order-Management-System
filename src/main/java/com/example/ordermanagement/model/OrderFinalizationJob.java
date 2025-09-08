package com.example.ordermanagement.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "order_finalization_jobs")
public class OrderFinalizationJob {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Long orderId;
  private LocalDateTime createdAt = LocalDateTime.now();
  private Boolean processed = false;
  private LocalDateTime processedAt;

  // getters/setters
  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Long getOrderId() { return orderId; }
  public void setOrderId(Long orderId) { this.orderId = orderId; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public Boolean getProcessed() { return processed; }
  public void setProcessed(Boolean processed) { this.processed = processed; }
  public LocalDateTime getProcessedAt() { return processedAt; }
  public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}
