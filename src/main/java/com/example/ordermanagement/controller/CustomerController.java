package com.example.ordermanagement.controller;

import com.example.ordermanagement.model.Customer;
import com.example.ordermanagement.repo.CustomerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/customers")
public class CustomerController {
  private final CustomerRepository customerRepository;
  public CustomerController(CustomerRepository customerRepository) {
    this.customerRepository = customerRepository;
  }

  @PostMapping
  public ResponseEntity<?> create(@RequestBody Customer c) {
    if (c.getName() == null || c.getEmail() == null) return ResponseEntity.badRequest().body("name & email required");
    Customer saved = customerRepository.save(c);
    return ResponseEntity.status(201).body(saved);
  }
}
