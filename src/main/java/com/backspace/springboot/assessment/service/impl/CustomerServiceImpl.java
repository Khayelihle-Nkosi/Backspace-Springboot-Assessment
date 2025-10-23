package com.backspace.springboot.assessment.service.impl;

import com.backspace.springboot.assessment.dto.CreateCustomerDto;
import com.backspace.springboot.assessment.dto.CustomerDto;
import com.backspace.springboot.assessment.entity.Customer;
import com.backspace.springboot.assessment.exception.ResourceNotFoundException;
import com.backspace.springboot.assessment.repository.CustomerRepository;
import com.backspace.springboot.assessment.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {
  private final CustomerRepository customerRepository;
  private final ModelMapper modelMapper;

  @Autowired
  public CustomerServiceImpl(CustomerRepository customerRepository, ModelMapper modelMapper) {
    this.customerRepository = customerRepository;
    this.modelMapper = modelMapper;
  }

  @Override
  public List<CustomerDto> getAllCustomers() {
    return customerRepository.findAll().stream()
      .map(c -> modelMapper.map(c, CustomerDto.class))
      .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public CustomerDto createCustomer(CreateCustomerDto dto) {
    Customer customer = modelMapper.map(dto, Customer.class);
    Customer saved = customerRepository.save(customer);
    return modelMapper.map(saved, CustomerDto.class);
  }

  @Override
  @Transactional
  public CustomerDto updateCustomer(Long id, CreateCustomerDto dto) {
    Customer existing = customerRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id " + id));
    existing.setName(dto.getName());
    existing.setSurname(dto.getSurname());
    existing.setPhoneNr(dto.getPhoneNr());
    existing.setEmail(dto.getEmail());
    Customer saved = customerRepository.save(existing);
    return modelMapper.map(saved, CustomerDto.class);
  }

  @Override
  @Transactional
  public void deleteCustomer(Long id) {
    if (!customerRepository.existsById(id)) {
      throw new ResourceNotFoundException("Customer not found with id " + id);
    }
    customerRepository.deleteById(id);
  }
}
