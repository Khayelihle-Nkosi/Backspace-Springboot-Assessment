package com.backspace.springboot.assessment.service;

import com.backspace.springboot.assessment.dto.CreateProductDto;
import com.backspace.springboot.assessment.dto.ProductDto;

import java.util.List;

public interface ProductService {
  List<ProductDto> getAllProducts();
  ProductDto createProduct(CreateProductDto dto);
  ProductDto updateProduct(Long id, CreateProductDto dto);
  void deleteProduct(Long id);
}
