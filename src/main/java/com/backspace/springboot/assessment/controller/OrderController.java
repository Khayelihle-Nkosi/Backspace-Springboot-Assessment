package com.backspace.springboot.assessment.controller;

import com.backspace.springboot.assessment.dto.CreateOrderDto;
import com.backspace.springboot.assessment.dto.OrderDetailsDto;
import com.backspace.springboot.assessment.dto.OrderDto;
import com.backspace.springboot.assessment.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderController {
  private final OrderService orderService;

  @Autowired
  public OrderController(OrderService orderService) {
    this.orderService = orderService;
  }

  @GetMapping("/customer")
  public List<OrderDetailsDto> getOrdersForCustomer(@RequestHeader("X-Customer-Id") Long customerId) {
    return orderService.getOrdersForCustomer(customerId);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public OrderDto createOrder(@RequestHeader("X-Customer-Id") Long customerId, @Valid @RequestBody CreateOrderDto dto) {
    return orderService.createOrder(customerId, dto);
  }

  @PutMapping
  public OrderDto updateOrder(@RequestHeader("X-Order-Id") Long orderId, @Valid @RequestBody CreateOrderDto dto) {
    return orderService.updateOrder(orderId, dto);
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteOrder(@RequestHeader("X-Order-Id") Long orderId) {
    orderService.deleteOrder(orderId);
  }
}
