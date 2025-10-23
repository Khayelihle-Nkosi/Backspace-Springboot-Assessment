package com.backspace.springboot.assessment.service;

import com.backspace.springboot.assessment.dto.CreateOrderDto;
import com.backspace.springboot.assessment.dto.OrderDetailsDto;
import com.backspace.springboot.assessment.dto.OrderDto;

import java.util.List;

public interface OrderService {
  List<OrderDetailsDto> getOrdersForCustomer(Long customerId);
  OrderDto createOrder(Long customerId, CreateOrderDto dto);
  OrderDto updateOrder(Long orderId, CreateOrderDto dto);
  void deleteOrder(Long orderId);
}
