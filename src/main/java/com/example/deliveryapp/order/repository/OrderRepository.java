package com.example.deliveryapp.order.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliveryapp.order.domain.Order;

public interface OrderRepository  extends JpaRepository<Order, Long>{

	@EntityGraph(attributePaths = "store")
	Page<Order> findByUserId(Long userId, Pageable pageable);
	
	Optional<Order> findByUserIdAndIdempotencyKey(Long userId, String idempotencyKey);
	
}
