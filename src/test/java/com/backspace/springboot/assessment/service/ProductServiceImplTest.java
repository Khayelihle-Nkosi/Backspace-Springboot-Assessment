package com.backspace.springboot.assessment.service;

import com.backspace.springboot.assessment.dto.CreateProductDto;
import com.backspace.springboot.assessment.dto.ProductDto;
import com.backspace.springboot.assessment.entity.Product;
import com.backspace.springboot.assessment.exception.ResourceNotFoundException;
import com.backspace.springboot.assessment.repository.ProductRepository;
import com.backspace.springboot.assessment.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.mockito.ArgumentCaptor;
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

class ProductServiceImplTest {

  @Mock
  private ProductRepository productRepository;

  @Mock
  private ModelMapper modelMapper;

  @InjectMocks
  private ProductServiceImpl productService;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    modelMapper = new ModelMapper();
    productService = new ProductServiceImpl(productRepository, modelMapper);
  }

  @Test
  void getAllProducts_returnsMappedDtos() {
    Product p1 = new Product(); p1.setId(1L); p1.setName("A"); p1.setDescription("d"); p1.setPrice(1.23);
    Product p2 = new Product(); p2.setId(2L); p2.setName("B"); p2.setDescription("e"); p2.setPrice(4.56);
    when(productRepository.findAll()).thenReturn(List.of(p1, p2));

    List<ProductDto> out = productService.getAllProducts();

    assertThat(out).hasSize(2);
    assertThat(out.get(0).getId()).isEqualTo(1L);
    assertThat(out.get(1).getName()).isEqualTo("B");
    verify(productRepository).findAll();
  }

  @Test
  void createProduct_mapsAndSaves() {
    CreateProductDto in = new CreateProductDto();
    in.setName("Widget"); in.setDescription("desc"); in.setPrice(9.99);
    Product saved = new Product(); saved.setId(10L); saved.setName("Widget"); saved.setDescription("desc"); saved.setPrice(9.99);
    when(productRepository.save(any(Product.class))).thenReturn(saved);

    ProductDto out = productService.createProduct(in);

    ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
    verify(productRepository).save(captor.capture());
    Product toSave = captor.getValue();
    assertThat(toSave.getName()).isEqualTo("Widget");
    assertThat(out.getId()).isEqualTo(10L);
  }

  @Test
  void updateProduct_whenNotFound_throws404() {
    when(productRepository.findById(99L)).thenReturn(Optional.empty());

    CreateProductDto in = new CreateProductDto(); in.setName("X"); in.setPrice(1.0);

    assertThatThrownBy(() -> productService.updateProduct(99L, in))
      .isInstanceOf(ResourceNotFoundException.class)
      .hasMessageContaining("99");
  }

  @Test
  void updateProduct_updatesFieldsAndSaves() {
    Product existing = new Product(); existing.setId(5L); existing.setName("Old"); existing.setDescription("Old"); existing.setPrice(2.0);
    when(productRepository.findById(5L)).thenReturn(Optional.of(existing));
    Product saved = new Product(); saved.setId(5L); saved.setName("New"); saved.setDescription("NewD"); saved.setPrice(3.5);
    when(productRepository.save(any(Product.class))).thenReturn(saved);

    CreateProductDto in = new CreateProductDto(); in.setName("New"); in.setDescription("NewD"); in.setPrice(3.5);

    ProductDto out = productService.updateProduct(5L, in);

    assertThat(out.getName()).isEqualTo("New");
    verify(productRepository, times(1)).save(existing);
  }

  @Test
  void deleteProduct_whenNotFound_throws404() {
    when(productRepository.existsById(77L)).thenReturn(false);

    assertThatThrownBy(() -> productService.deleteProduct(77L))
      .isInstanceOf(ResourceNotFoundException.class)
      .hasMessageContaining("77");
  }

  @Test
  void deleteProduct_whenFound_deletes() {
    when(productRepository.existsById(12L)).thenReturn(true);

    productService.deleteProduct(12L);

    verify(productRepository).deleteById(12L);
  }
}
