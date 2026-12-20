package com.example.deliveryapp.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliveryapp.order.domain.Order;

public interface OrderRepository  extends JpaRepository<Order, Long>{

}
