package com.example.deliveryapp.order.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.example.deliveryapp.order.domain.Order;
import com.example.deliveryapp.order.domain.OrderItem;
import com.example.deliveryapp.order.domain.OrderStatus;

public record OrderResponse(
		Long id,
		Long storeId,
		String storeName,
		OrderStatus status,
		List<OrderItemResponse> items,
		int itemsPrice,
		int deliveryFee,
		int totalPrice,
		LocalDateTime createdAt
) {

	public record OrderItemResponse(
			String menuName,
			int menuPrice,
			int quantity,
			int itemTotalPrice
	) {
		public static OrderItemResponse from(OrderItem item) {
			return new OrderItemResponse(item.getMenuName(), item.getMenuPrice(),
					item.getQuantity(), item.getItemTotalPrice());
		}
	}

	public static OrderResponse from(Order order) {
		return new OrderResponse(
				order.getId(),
				order.getStore().getId(),
				order.getStore().getName(),
				order.getStatus(),
				order.getOrderItems().stream().map(OrderItemResponse::from).toList(),
				order.getItemsPrice(),
				order.getDeliveryFee(),
				order.getTotalPrice(),
				order.getCreatedAt());
	}
	
}
