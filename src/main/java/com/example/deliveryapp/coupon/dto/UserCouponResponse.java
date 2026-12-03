package com.example.deliveryapp.coupon.dto;

import java.time.LocalDateTime;

import com.example.deliveryapp.coupon.domain.UserCoupon;

public record UserCouponResponse(
		
		Long id,
		Long userId,
		Long couponId,
		String couponName,
		boolean used,
		LocalDateTime issuedAt
		
){
	
	public static UserCouponResponse from(UserCoupon userCoupon) {
		return new UserCouponResponse(
				userCoupon.getId(),
				userCoupon.getUser().getId(),
				userCoupon.getCoupon().getId(),
				userCoupon.getCoupon().getName(),
				userCoupon.isUsed(),
				userCoupon.getCreatedAt());
	}
	
}
