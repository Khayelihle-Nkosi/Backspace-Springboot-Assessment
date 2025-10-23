package com.backspace.springboot.assessment.service;

import com.backspace.springboot.assessment.dto.CreateOrderDto;
import com.backspace.springboot.assessment.dto.OrderDetailsDto;
import com.backspace.springboot.assessment.dto.OrderDto;
import com.backspace.springboot.assessment.entity.Customer;
import com.backspace.springboot.assessment.entity.Order;
import com.backspace.springboot.assessment.entity.Product;
import com.backspace.springboot.assessment.exception.ResourceNotFoundException;
import com.backspace.springboot.assessment.repository.CustomerRepository;
import com.backspace.springboot.assessment.repository.OrderRepository;
import com.backspace.springboot.assessment.repository.ProductRepository;
import com.backspace.springboot.assessment.service.impl.OrderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceImplTest {

  @Mock private OrderRepository orderRepository;
  @Mock private CustomerRepository customerRepository;
  @Mock private ProductRepository productRepository;

  @Mock private ModelMapper modelMapper;

  @InjectMocks private OrderServiceImpl orderService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    modelMapper = new ModelMapper();
    orderService = new OrderServiceImpl(orderRepository, customerRepository, productRepository, modelMapper);
  }

  @Test
  void getOrdersForCustomer_whenCustomerMissing_throws404() {
    when(customerRepository.existsById(1L)).thenReturn(false);

    assertThatThrownBy(() -> orderService.getOrdersForCustomer(1L))
      .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void getOrdersForCustomer_returnsMappedDetails() {
    when(customerRepository.existsById(2L)).thenReturn(true);
    Customer c = new Customer(); c.setId(2L); c.setName("John"); c.setSurname("Doe");
    Product p = new Product(); p.setId(8L); p.setName("Widget");
    Order o = new Order(); o.setId(3L); o.setCustomer(c); o.setProduct(p); o.setQuantity(2);
    when(orderRepository.findByCustomerId(2L)).thenReturn(List.of(o));

    List<OrderDetailsDto> out = orderService.getOrdersForCustomer(2L);

    assertThat(out).hasSize(1);
    assertThat(out.get(0).getProduct().getId()).isEqualTo(8L);
  }

  @Test
  void createOrder_happyPath_returnsDto() {
    Customer c = new Customer(); c.setId(5L);
    Product p = new Product(); p.setId(9L);
    when(customerRepository.findById(5L)).thenReturn(Optional.of(c));
    when(productRepository.findById(9L)).thenReturn(Optional.of(p));

    CreateOrderDto in = new CreateOrderDto(); in.setProductId(9L); in.setQuantity(3);

    Order saved = new Order(); saved.setId(11L); saved.setCustomer(c); saved.setProduct(p); saved.setQuantity(3); saved.setOrderReferenceNumber("R-1");
    when(orderRepository.save(any(Order.class))).thenReturn(saved);

    OrderDto out = orderService.createOrder(5L, in);

    assertThat(out.getId()).isEqualTo(11L);
    assertThat(out.getCustomerId()).isEqualTo(5L);
    assertThat(out.getProductId()).isEqualTo(9L);
  }

  @Test
  void createOrder_whenCustomerNotFound_throws404() {
    when(customerRepository.findById(1L)).thenReturn(Optional.empty());

    CreateOrderDto in = new CreateOrderDto(); in.setProductId(2L); in.setQuantity(1);

    assertThatThrownBy(() -> orderService.createOrder(1L, in))
      .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void createOrder_retriesOnDuplicateRef_thenSucceeds() {
    Customer c = new Customer(); c.setId(5L);
    Product p = new Product(); p.setId(9L);
    when(customerRepository.findById(5L)).thenReturn(Optional.of(c));
    when(productRepository.findById(9L)).thenReturn(Optional.of(p));

    // First save throws unique constraint violation, second succeeds
    when(orderRepository.save(any(Order.class)))
      .thenThrow(new DataIntegrityViolationException("duplicate"))
      .thenAnswer(inv -> {
        Order o = inv.getArgument(0);
        o.setId(100L);
        return o;
      });

    CreateOrderDto in = new CreateOrderDto(); in.setProductId(9L); in.setQuantity(1);
    OrderDto out = orderService.createOrder(5L, in);

    assertThat(out.getId()).isEqualTo(100L);
    verify(orderRepository, times(2)).save(any(Order.class));
  }

  @Test
  void updateOrder_whenOrderMissing_throws404() {
    when(orderRepository.findById(7L)).thenReturn(Optional.empty());
    CreateOrderDto in = new CreateOrderDto(); in.setProductId(1L); in.setQuantity(1);

    assertThatThrownBy(() -> orderService.updateOrder(7L, in))
      .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void updateOrder_whenProductMissing_throws404() {
    Order existing = new Order(); existing.setId(7L); existing.setCustomer(new Customer());
    when(orderRepository.findById(7L)).thenReturn(Optional.of(existing));
    when(productRepository.findById(3L)).thenReturn(Optional.empty());

    CreateOrderDto in = new CreateOrderDto(); in.setProductId(3L); in.setQuantity(5);

    assertThatThrownBy(() -> orderService.updateOrder(7L, in))
      .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void deleteOrder_whenNotFound_throws404() {
    when(orderRepository.existsById(50L)).thenReturn(false);

    assertThatThrownBy(() -> orderService.deleteOrder(50L))
      .isInstanceOf(ResourceNotFoundException.class);
  }
}
