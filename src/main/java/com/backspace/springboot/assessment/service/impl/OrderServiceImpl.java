package com.backspace.springboot.assessment.service.impl;

import com.backspace.springboot.assessment.dto.*;
import com.backspace.springboot.assessment.entity.Customer;
import com.backspace.springboot.assessment.entity.Order;
import com.backspace.springboot.assessment.entity.Product;
import com.backspace.springboot.assessment.exception.ResourceNotFoundException;
import com.backspace.springboot.assessment.repository.CustomerRepository;
import com.backspace.springboot.assessment.repository.OrderRepository;
import com.backspace.springboot.assessment.repository.ProductRepository;
import com.backspace.springboot.assessment.service.OrderService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

  private final OrderRepository orderRepository;
  private final CustomerRepository customerRepository;
  private final ProductRepository productRepository;
  private final ModelMapper modelMapper;
  private final Random random = new Random();
  private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");

  @Autowired
  public OrderServiceImpl(OrderRepository orderRepository,
                          CustomerRepository customerRepository,
                          ProductRepository productRepository,
                          ModelMapper modelMapper) {
    this.orderRepository = orderRepository;
    this.customerRepository = customerRepository;
    this.productRepository = productRepository;
    this.modelMapper = modelMapper;
  }

  @Transactional(readOnly = true)
  @Override
  public List<OrderDetailsDto> getOrdersForCustomer(Long customerId) {
    if (!customerRepository.existsById(customerId)) {
      throw new ResourceNotFoundException("Customer not found with id " + customerId);
    }
    List<Order> orders = orderRepository.findByCustomerId(customerId);
    return returnOrderDetailsDtos(orders);
  }

  @Override
  @Transactional
  public OrderDto createOrder(Long customerId, CreateOrderDto dto) {
    Customer customer = customerRepository.findById(customerId)
      .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + customerId));
    Product product = productRepository.findById(dto.getProductId())
      .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + dto.getProductId()));

    Order order = new Order();
    order.setCustomer(customer);
    order.setProduct(product);
    order.setQuantity(dto.getQuantity());

    // generate unique order reference with retry on collision
    String ref;
    int attempts = 0;
    while (attempts < 5) {
      ref = generateReference();
      order.setOrderReferenceNumber(ref);
      try {
        Order saved = orderRepository.save(order);
        OrderDto out = modelMapper.map(saved, OrderDto.class);
        out.setCustomerId(saved.getCustomer().getId());
        out.setProductId(saved.getProduct().getId());
        return out;
      } catch (DataIntegrityViolationException ex) {
        attempts++;
      }
    }
    throw new RuntimeException("Could not generate unique order reference after " + attempts + " attempts");
  }

  @Override
  @Transactional
  public OrderDto updateOrder(Long orderId, CreateOrderDto dto) {
    Order existing = orderRepository.findById(orderId)
      .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + orderId));

    Product product = productRepository.findById(dto.getProductId())
      .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + dto.getProductId()));

    existing.setProduct(product);
    existing.setQuantity(dto.getQuantity());
    Order saved = orderRepository.save(existing);
    OrderDto out = modelMapper.map(saved, OrderDto.class);
    out.setCustomerId(saved.getCustomer().getId());
    out.setProductId(saved.getProduct().getId());
    return out;
  }

  @Override
  @Transactional
  public void deleteOrder(Long orderId) {
    if (!orderRepository.existsById(orderId)) {
      throw new ResourceNotFoundException("Order not found with id " + orderId);
    }
    orderRepository.deleteById(orderId);
  }

  private String generateReference() {
    String date = LocalDate.now().format(fmt);
    int num = random.nextInt(10_000);
    return String.format("%s-%04d", date, num);
  }

  private List<OrderDetailsDto> returnOrderDetailsDtos(List<Order> orders) {
    return orders.stream()
      .map(o -> {
        OrderDetailsDto dto = modelMapper.map(o, OrderDetailsDto.class);
        dto.setCustomer(modelMapper.map(o.getCustomer(), CustomerDto.class));
        dto.setProduct(modelMapper.map(o.getProduct(), ProductDto.class));
        return dto;
      })
      .collect(Collectors.toList());
  }
}
