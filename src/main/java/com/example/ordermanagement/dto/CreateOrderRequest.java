package com.example.ordermanagement.dto;

import java.math.BigDecimal;
import java.util.List;

public class CreateOrderRequest {
  public Long customerId;
  public List<Item> items;

  public static class Item {
    public String productName;
    public BigDecimal price;
    public Integer quantity;
  }
}
