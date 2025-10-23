package com.backspace.springboot.assessment.service.impl;

import com.backspace.springboot.assessment.dto.CreateProductDto;
import com.backspace.springboot.assessment.dto.ProductDto;
import com.backspace.springboot.assessment.entity.Product;
import com.backspace.springboot.assessment.exception.ResourceNotFoundException;
import com.backspace.springboot.assessment.repository.ProductRepository;
import com.backspace.springboot.assessment.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {
  private final ProductRepository productRepository;
  private final ModelMapper modelMapper;

  @Autowired
  public ProductServiceImpl(ProductRepository productRepository, ModelMapper modelMapper) {
    this.productRepository = productRepository;
    this.modelMapper = modelMapper;
  }

  @Override
  public List<ProductDto> getAllProducts() {
    return productRepository.findAll().stream()
      .map(p -> modelMapper.map(p, ProductDto.class))
      .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public ProductDto createProduct(CreateProductDto dto) {
    Product product = modelMapper.map(dto, Product.class);
    Product saved = productRepository.save(product);
    return modelMapper.map(saved, ProductDto.class);
  }

  @Override
  @Transactional
  public ProductDto updateProduct(Long id, CreateProductDto dto) {
    Product existing = productRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    existing.setName(dto.getName());
    existing.setDescription(dto.getDescription());
    existing.setPrice(dto.getPrice());
    Product saved = productRepository.save(existing);
    return modelMapper.map(saved, ProductDto.class);
  }

  @Override
  @Transactional
  public void deleteProduct(Long id) {
    if (!productRepository.existsById(id)) {
      throw new ResourceNotFoundException("Product not found with id " + id);
    }
    productRepository.deleteById(id);
  }
}
