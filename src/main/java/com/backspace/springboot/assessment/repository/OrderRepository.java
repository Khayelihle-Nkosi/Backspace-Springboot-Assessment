package com.backspace.springboot.assessment.repository;

import com.backspace.springboot.assessment.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long>{

  @Query("select o from Order o  join fetch o.customer c join fetch o.product p where o.customer.id = :customerId order by o.createdAt desc")
  List<Order> findByCustomerId(Long customerId);
}
