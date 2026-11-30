package com.example.deliveryapp.coupon.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.deliveryapp.coupon.domain.UserCoupon;

public interface UserCouponRepository extends JpaRepository<UserCoupon, Long>{
	
	boolean existsByUserIdAndCouponId(Long userId, Long couponId);

	long countByCouponId(Long couponId);
	
}
