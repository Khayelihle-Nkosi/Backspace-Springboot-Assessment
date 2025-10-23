package com.backspace.springboot.assessment.service;

import com.backspace.springboot.assessment.dto.CreateCustomerDto;
import com.backspace.springboot.assessment.dto.CustomerDto;

import java.util.List;

public interface CustomerService {
  List<CustomerDto> getAllCustomers();
  CustomerDto createCustomer(CreateCustomerDto dto);
  CustomerDto updateCustomer(Long id, CreateCustomerDto dto);
  void deleteCustomer(Long id);

}
