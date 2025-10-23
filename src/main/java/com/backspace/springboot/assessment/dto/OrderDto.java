package com.backspace.springboot.assessment.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class OrderDto {
  private Long id;
  private String orderReferenceNumber;
  private Long customerId;
  private Long productId;
  private Integer quantity;
  private Instant createdAt;
}
