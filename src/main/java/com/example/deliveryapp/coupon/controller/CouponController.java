package com.example.deliveryapp.coupon.controller;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.deliveryapp.coupon.dto.CouponCreateRequest;
import com.example.deliveryapp.coupon.dto.CouponIssueRequest;
import com.example.deliveryapp.coupon.dto.CouponResponse;
import com.example.deliveryapp.coupon.dto.UserCouponResponse;
import com.example.deliveryapp.coupon.service.CouponService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
public class CouponController {

	private final CouponService couponService;

	@PostMapping
	public ResponseEntity<CouponResponse> create(@Valid @RequestBody CouponCreateRequest request) {
		CouponResponse response = couponService.create(request);
		return ResponseEntity
				.created(URI.create("/api/coupons/" + response.id()))
				.body(response);
	}

	@GetMapping("/{couponId}")
	public ResponseEntity<CouponResponse> getCoupon(@PathVariable Long couponId) {
		return ResponseEntity.ok(couponService.findById(couponId));
	}

	@PostMapping("/{couponId}/issue")
	public ResponseEntity<UserCouponResponse> issue(
			@PathVariable Long couponId,
			@Valid @RequestBody CouponIssueRequest request) {
		UserCouponResponse response = couponService.issue(couponId, request.userId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
	@PostMapping("/{couponId}/issue/redis")
	public ResponseEntity<UserCouponResponse> issueWithRedis(
			@PathVariable Long couponId,
			@Valid @RequestBody CouponIssueRequest request) {
		UserCouponResponse response = couponService.issueWithRedis(couponId, request.userId());
		return ResponseEntity.status(HttpStatus.CREATED).body(response);
	}
	
}
