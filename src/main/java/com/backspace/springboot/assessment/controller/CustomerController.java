package com.backspace.springboot.assessment.controller;

import com.backspace.springboot.assessment.dto.CreateCustomerDto;
import com.backspace.springboot.assessment.dto.CustomerDto;
import com.backspace.springboot.assessment.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@Validated
public class CustomerController {
  private final CustomerService customerService;

  @Autowired
  public CustomerController(CustomerService customerService) {
    this.customerService = customerService;
  }

  @GetMapping("/all")
  public List<CustomerDto> listCustomers() {
    return customerService.getAllCustomers();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public CustomerDto createCustomer(@Valid @RequestBody CreateCustomerDto dto) {
    return customerService.createCustomer(dto);
  }

  @PutMapping
  public CustomerDto updateCustomer(@RequestHeader("X-Customer-Id") Long customerId, @Valid @RequestBody CreateCustomerDto dto) {
    return customerService.updateCustomer(customerId, dto);
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteCustomer(@RequestHeader("X-Customer-Id") Long customerId) {
    customerService.deleteCustomer(customerId);
  }
}
