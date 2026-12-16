package com.example.deliveryapp.store.dto;

import com.example.deliveryapp.store.domain.StoreStatus;

public record StoreSearchCond(
		String name,
		StoreStatus status,
		Integer maxMinOrderPrice
) {

}
