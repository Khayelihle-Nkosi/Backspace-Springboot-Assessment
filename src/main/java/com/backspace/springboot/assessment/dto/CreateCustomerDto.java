package com.backspace.springboot.assessment.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateCustomerDto {
  @NotBlank
  private String name;
  @NotBlank private String surname;
  @Pattern(regexp = "^[0-9+ ]{7,20}$", message = "Invalid phone number format")
  private String phoneNr;
  @Email
  @NotBlank private String email;
}
