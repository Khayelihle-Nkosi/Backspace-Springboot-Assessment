package com.backspace.springboot.assessment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateProductDto {
  @NotBlank
  private String name;
  private String description;
  @NotNull
  @DecimalMin(value = "0.01", message = "Price must be positive")
  private Double price;
}
