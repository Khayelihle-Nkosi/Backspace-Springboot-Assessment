package com.backspace.springboot.assessment.repository;

import com.backspace.springboot.assessment.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProductRepository extends JpaRepository<Product, Long> {
}
