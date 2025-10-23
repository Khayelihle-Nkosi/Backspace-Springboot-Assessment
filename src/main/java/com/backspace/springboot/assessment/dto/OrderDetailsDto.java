package com.backspace.springboot.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderDetailsDto {
  private Long id;
  private String orderReferenceNumber;
  private Integer quantity;
  private Instant createdAt;

  private CustomerDto customer;
  private ProductDto product;
}
