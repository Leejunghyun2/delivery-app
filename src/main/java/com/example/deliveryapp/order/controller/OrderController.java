package com.example.deliveryapp.order.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.deliveryapp.order.dto.OrderCreateRequest;
import com.example.deliveryapp.order.dto.OrderResponse;
import com.example.deliveryapp.order.service.OrderService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<OrderResponse> create(
			@AuthenticationPrincipal Long userId,
			@Valid @RequestBody OrderCreateRequest request) {
		OrderResponse response = orderService.create(userId, request);
		return ResponseEntity.created(URI.create("/api/orders/" + response.id())).body(response);
	}
}