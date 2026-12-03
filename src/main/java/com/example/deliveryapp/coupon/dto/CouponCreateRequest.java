package com.example.deliveryapp.coupon.dto;

import com.example.deliveryapp.coupon.domain.Coupon;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CouponCreateRequest(
		@NotBlank(message = "쿠폰 이름은 필수입니다.")
		@Size(max = 100, message = "쿠폰 이름은 100자 이하여야 합니다.")
		String name,

		@Positive(message = "할인 금액은 1원 이상이어야 합니다.")
		int discountAmount,

		@Positive(message = "발급 수량은 1장 이상이어야 합니다.")
		int totalQuantity
) {
	
	public Coupon toEntity() {
		return Coupon.builder()
				.name(name)
				.discountAmount(discountAmount)
				.totalQuantity(totalQuantity)
				.build();
	}
	
}
