package com.backspace.springboot.assessment.controller;

import com.backspace.springboot.assessment.dto.CreateProductDto;
import com.backspace.springboot.assessment.dto.ProductDto;
import com.backspace.springboot.assessment.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@Validated
public class ProductController {
  private final ProductService productService;

  @Autowired
  public ProductController(ProductService productService) {
    this.productService = productService;
  }

  @GetMapping("/all")
  public List<ProductDto> listProducts() {
    return productService.getAllProducts();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public ProductDto createProduct(@Valid @RequestBody CreateProductDto dto) {
    return productService.createProduct(dto);
  }

  @PutMapping
  public ProductDto updateProduct(@RequestHeader("X-Product-Id") Long productId, @Valid @RequestBody CreateProductDto dto) {
    return productService.updateProduct(productId, dto);
  }

  @DeleteMapping
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteProduct(@RequestHeader("X-Product-Id") Long productId) {
    productService.deleteProduct(productId);
  }
}
