package com.example.deliveryapp.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record OrderCreateRequest(
		@NotNull(message = "가게 ID는 필수입니다.")
		Long storeId,

		@NotEmpty(message = "주문할 메뉴를 하나 이상 선택해 주세요.")
		List<@Valid OrderItemRequest> items
) {

	public record OrderItemRequest(
			@NotNull(message = "메뉴 ID는 필수입니다.")
			Long menuId,

			@Min(value = 1, message = "수량은 1개 이상이어야 합니다.")
			@Max(value = 99, message = "수량은 99개 이하여야 합니다.")
			int quantity
	) {
	}
	
}
