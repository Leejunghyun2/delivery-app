package com.example.deliveryapp.order.domain;

public enum OrderStatus {
	
	ORDERED,     // 주문 접수
	ACCEPTED,    // 가게 수락
	REJECTED,    // 가게 거절
	COOKING,     // 조리 중
	DELIVERING,  // 배달 중
	COMPLETED,   // 배달 완료
	CANCELED;    // 고객 취소
	
	public boolean canChangeTo(OrderStatus next) {
		return switch (this) {
			case ORDERED -> next == ACCEPTED || next == REJECTED || next == CANCELED;
			case ACCEPTED -> next == COOKING;
			case COOKING -> next == DELIVERING;
			case DELIVERING -> next == COMPLETED;
			case REJECTED, COMPLETED, CANCELED -> false;
		};
	}
	
}
