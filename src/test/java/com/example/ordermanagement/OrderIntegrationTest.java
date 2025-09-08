package com.example.ordermanagement;

import com.example.ordermanagement.dto.CreateOrderRequest;
import com.example.ordermanagement.model.Customer;
import com.example.ordermanagement.repo.CustomerRepository;
import com.example.ordermanagement.repo.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import static org.awaitility.Awaitility.await;
import java.util.concurrent.TimeUnit;

@SpringBootTest
public class OrderIntegrationTest {
  @Autowired CustomerRepository customerRepository;
  @Autowired OrderRepository orderRepository;

  @Test
  public void testCreateAndFinalize() {
    Customer c = new Customer();
    c.setName("Test"); c.setEmail("t@example.com"); customerRepository.save(c);
    // Note: We rely on scheduled finalizer to run within a few seconds; the test just asserts eventual state.
    // Create order via repository
    var order = new com.example.ordermanagement.model.Order();
    order.setCustomer(c);
    var item = new com.example.ordermanagement.model.OrderItem();
    item.setOrder(order);
    item.setPrice(new BigDecimal("10.00"));
    item.setQuantity(2);
    order.getItems().add(item);
    orderRepository.save(order);
    // wait for scheduled job to pick it up
    await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
      var o = orderRepository.findById(order.getId()).get();
      assert("CONFIRMED".equals(o.getStatus()));
      assert(o.getTotalValue().doubleValue() == 20.0);
    });
  }
}
