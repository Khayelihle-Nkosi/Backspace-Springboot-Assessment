package com.backspace.springboot.assessment.service;

import com.backspace.springboot.assessment.dto.CreateCustomerDto;
import com.backspace.springboot.assessment.dto.CustomerDto;
import com.backspace.springboot.assessment.entity.Customer;
import com.backspace.springboot.assessment.exception.ResourceNotFoundException;
import com.backspace.springboot.assessment.repository.CustomerRepository;
import com.backspace.springboot.assessment.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CustomerServiceImplTest {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private ModelMapper modelMapper;

  @InjectMocks
  private CustomerServiceImpl customerService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    modelMapper = new ModelMapper();
    customerService = new CustomerServiceImpl(customerRepository, modelMapper);
  }

  @Test
  void getAllCustomers_returnsDtos() {
    Customer c1 = new Customer(); c1.setId(1L); c1.setName("John"); c1.setSurname("Doe"); c1.setEmail("john@a.com");
    when(customerRepository.findAll()).thenReturn(List.of(c1));

    List<CustomerDto> out = customerService.getAllCustomers();

    assertThat(out).hasSize(1);
    assertThat(out.getFirst().getId()).isEqualTo(1L);
  }

  @Test
  void createCustomer_mapsAndSaves() {
    CreateCustomerDto in = new CreateCustomerDto();
    in.setName("Jane"); in.setSurname("Doe"); in.setEmail("jane@a.com"); in.setPhoneNr("0821234567");
    Customer saved = new Customer(); saved.setId(2L); saved.setName("Jane"); saved.setSurname("Doe"); saved.setEmail("jane@a.com");
    when(customerRepository.save(any(Customer.class))).thenReturn(saved);

    CustomerDto out = customerService.createCustomer(in);

    assertThat(out.getId()).isEqualTo(2L);
    verify(customerRepository).save(any(Customer.class));
  }

  @Test
  void updateCustomer_notFound_throws404() {
    when(customerRepository.findById(9L)).thenReturn(Optional.empty());

    CreateCustomerDto in = new CreateCustomerDto(); in.setName("N"); in.setSurname("S"); in.setEmail("e@a.com");

    assertThatThrownBy(() -> customerService.updateCustomer(9L, in))
      .isInstanceOf(ResourceNotFoundException.class)
      .hasMessageContaining("9");
  }

  @Test
  void updateCustomer_updatesAndSaves() {
    Customer existing = new Customer(); existing.setId(3L); existing.setName("Old"); existing.setSurname("Old"); existing.setEmail("old@a.com");
    when(customerRepository.findById(3L)).thenReturn(Optional.of(existing));
    when(customerRepository.save(existing)).thenAnswer(i -> i.getArgument(0));

    CreateCustomerDto in = new CreateCustomerDto(); in.setName("New"); in.setSurname("New"); in.setEmail("new@a.com"); in.setPhoneNr("0812345678");

    CustomerDto out = customerService.updateCustomer(3L, in);

    assertThat(out.getName()).isEqualTo("New");
    verify(customerRepository).save(existing);
  }

  @Test
  void deleteCustomer_notFound_throws404() {
    when(customerRepository.existsById(55L)).thenReturn(false);

    assertThatThrownBy(() -> customerService.deleteCustomer(55L))
      .isInstanceOf(ResourceNotFoundException.class);
  }

  @Test
  void deleteCustomer_whenFound_deletes() {
    when(customerRepository.existsById(4L)).thenReturn(true);

    customerService.deleteCustomer(4L);

    verify(customerRepository).deleteById(4L);
  }
}
