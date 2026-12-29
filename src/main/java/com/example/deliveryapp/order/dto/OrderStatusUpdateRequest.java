package com.example.deliveryapp.order.dto;

import com.example.deliveryapp.order.domain.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record OrderStatusUpdateRequest(
		@NotNull OrderStatus status
) {
}