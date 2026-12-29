package com.example.deliveryapp.order.controller;

import java.net.URI;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.deliveryapp.global.response.PageResponse;
import com.example.deliveryapp.order.dto.OrderCreateRequest;
import com.example.deliveryapp.order.dto.OrderResponse;
import com.example.deliveryapp.order.dto.OrderStatusUpdateRequest;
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
			@RequestHeader("Idempotency-Key") UUID idempotencyKey,
			@Valid @RequestBody OrderCreateRequest request) {
		OrderResponse response = orderService.create(userId, idempotencyKey.toString(), request);
		return ResponseEntity.created(URI.create("/api/orders/" + response.id())).body(response);
	}

	@GetMapping("/{orderId}")
	public ResponseEntity<OrderResponse> getMyOrder(
			@AuthenticationPrincipal Long userId,
			@PathVariable Long orderId) {
		return ResponseEntity.ok(orderService.findMyOrder(userId, orderId));
	}

	@GetMapping
	public ResponseEntity<PageResponse<OrderResponse>> getMyOrders(
			@AuthenticationPrincipal Long userId,
			@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return ResponseEntity.ok(orderService.findMyOrders(userId, pageable));
	}
	
	@PostMapping("/{orderId}/cancel")
	public ResponseEntity<OrderResponse> cancel(
			@AuthenticationPrincipal Long userId,
			@PathVariable Long orderId) {
		return ResponseEntity.ok(orderService.cancel(userId, orderId));
	}
	
	@PatchMapping("/{orderId}/status")
	public ResponseEntity<OrderResponse> changeStatus(
			@AuthenticationPrincipal Long userId,
			@PathVariable Long orderId,
			@Valid @RequestBody OrderStatusUpdateRequest request) {
		return ResponseEntity.ok(orderService.changeStatus(userId, orderId, request));
	}
	
}