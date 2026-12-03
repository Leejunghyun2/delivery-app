package com.example.deliveryapp.coupon.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliveryapp.coupon.domain.Coupon;
import com.example.deliveryapp.coupon.domain.UserCoupon;
import com.example.deliveryapp.coupon.dto.CouponCreateRequest;
import com.example.deliveryapp.coupon.dto.CouponResponse;
import com.example.deliveryapp.coupon.dto.UserCouponResponse;
import com.example.deliveryapp.coupon.repository.CouponRedisRepository;
import com.example.deliveryapp.coupon.repository.CouponRepository;
import com.example.deliveryapp.coupon.repository.UserCouponRepository;
import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;
import com.example.deliveryapp.user.domain.User;
import com.example.deliveryapp.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CouponService {

	private final CouponRepository couponRepository;
	private final CouponRedisRepository couponRedisRepository;
	private final UserCouponRepository userCouponRepository;
	private final UserRepository userRepository;

	@Transactional
	public CouponResponse create(CouponCreateRequest request) {
		Coupon coupon = couponRepository.save(request.toEntity());
		return CouponResponse.from(coupon);
	}

	public CouponResponse findById(Long couponId) {
		return CouponResponse.from(findCoupon(couponId));
	}

	@Transactional
	public UserCouponResponse issue(Long couponId, Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
//		Coupon coupon = findCoupon(couponId);
		Coupon coupon = couponRepository.findByIdForUpdate(couponId)
				.orElseThrow(() -> new BusinessException(ErrorCode.COUPON_NOT_FOUND));

		if (userCouponRepository.existsByUserIdAndCouponId(userId, couponId)) {
			throw new BusinessException(ErrorCode.COUPON_ALREADY_ISSUED);
		}

		coupon.issue();

		UserCoupon userCoupon = userCouponRepository.save(
				UserCoupon.builder()
						.user(user)
						.coupon(coupon)
						.build());
		return UserCouponResponse.from(userCoupon);
	}
	
	@Transactional
	public UserCouponResponse issueWithRedis(Long couponId, Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
		Coupon coupon = findCoupon(couponId);

		Long added = couponRedisRepository.addIssuedUser(couponId, userId);
		if (added == null || added == 0) {
			throw new BusinessException(ErrorCode.COUPON_ALREADY_ISSUED);
		}

		Long count = couponRedisRepository.increaseCount(couponId);
		if (count > coupon.getTotalQuantity()) {
			throw new BusinessException(ErrorCode.COUPON_SOLD_OUT);
		}

		UserCoupon userCoupon = userCouponRepository.save(
				UserCoupon.builder()
						.user(user)
						.coupon(coupon)
						.build());
		return UserCouponResponse.from(userCoupon);
	}

	private Coupon findCoupon(Long couponId) {
		return couponRepository.findById(couponId)
				.orElseThrow(() -> new BusinessException(ErrorCode.COUPON_NOT_FOUND));
	}
	
}
