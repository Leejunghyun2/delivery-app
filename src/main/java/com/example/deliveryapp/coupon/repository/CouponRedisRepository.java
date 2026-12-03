package com.example.deliveryapp.coupon.repository;

import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class CouponRedisRepository {

	private final StringRedisTemplate redisTemplate;
	
	public Long increaseCount(Long couponId) {
		return redisTemplate.opsForValue().increment(countKey(couponId));
	}

	public Long addIssuedUser(Long couponId, Long userId) {
		return redisTemplate.opsForSet().add(usersKey(couponId), String.valueOf(userId));
	}

	public void clear(Long couponId) {
		redisTemplate.delete(List.of(countKey(couponId), usersKey(couponId)));
	}
	
	private String countKey(Long couponId) {
		return "coupon:" + couponId + ":count";
	}

	private String usersKey(Long couponId) {
		return "coupon:" + couponId + ":users";
	}
	
}
