package com.example.deliveryapp.store.dto;

import java.time.LocalDateTime;

import com.example.deliveryapp.store.domain.StoreStatus;

public record StoreListItem(
		Long id,
		String name,
		String ownerName,
		int minOrderPrice,
		int deliveryFee,
		StoreStatus status,
		LocalDateTime createdAt
) {

}
