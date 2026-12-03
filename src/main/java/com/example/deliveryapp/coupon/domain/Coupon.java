package com.example.deliveryapp.coupon.domain;

import com.example.deliveryapp.global.entity.BaseTimeEntity;
import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "coupons")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Coupon extends BaseTimeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(nullable = false)
	private int discountAmount;

	@Column(nullable = false)
	private int totalQuantity;

	@Column(nullable = false)
	private int issuedQuantity;

	@Builder
	private Coupon(String name, int discountAmount, int totalQuantity) {
		this.name = name;
		this.discountAmount = discountAmount;
		this.totalQuantity = totalQuantity;
		this.issuedQuantity = 0;
	}
	
	public void issue() {
		if (issuedQuantity >= totalQuantity) {
			throw new BusinessException(ErrorCode.COUPON_SOLD_OUT);
		}
		issuedQuantity++;
	}
	
}
