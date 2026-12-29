package com.example.deliveryapp.global.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
	
	//공통
	INVALID_INPUT_VALUE(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    INVALID_REQUEST_BODY(HttpStatus.BAD_REQUEST, "요청 본문 형식이 올바르지 않습니다."),
    RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "요청한 경로를 찾을 수 없습니다."),
    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED, "지원하지 않는 HTTP 메서드입니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "서버 내부 오류가 발생했습니다."),
    
    
    //회원
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 회원입니다."),
    DUPLICATE_EMAIL(HttpStatus.CONFLICT, "이미 사용 중인 이메일입니다."),
	
    
    //가게
	STORE_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 가게입니다."),
    NOT_STORE_OWNER(HttpStatus.FORBIDDEN, "가게를 등록할 권한이 없습니다."),
    FORBIDDEN_STORE_ACCESS(HttpStatus.FORBIDDEN, "본인 가게만 관리할 수 있습니다."),
    
    //메뉴
    MENU_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 메뉴입니다."),
	
    //쿠폰
	COUPON_NOT_FOUND(HttpStatus.NOT_FOUND, "쿠폰을 찾을 수 없습니다."),
	COUPON_SOLD_OUT(HttpStatus.CONFLICT, "쿠폰이 모두 소진되었습니다."),
	COUPON_ALREADY_ISSUED(HttpStatus.CONFLICT, "이미 발급받은 쿠폰입니다."),
	
	//SpringSecurity
	INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 올바르지 않습니다."),
	UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
	ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),
	INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "유효하지 않은 리프레시 토큰입니다."),
	REFRESH_TOKEN_REUSED(HttpStatus.UNAUTHORIZED, "이미 사용된 리프레시 토큰입니다. 다시 로그인해 주세요."),
	
	//주문
	ORDER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 주문입니다."),
	STORE_CLOSED(HttpStatus.CONFLICT, "영업 중인 가게가 아닙니다."),
	MENU_NOT_IN_STORE(HttpStatus.BAD_REQUEST, "해당 가게의 메뉴가 아닙니다."),
	MENU_SOLD_OUT(HttpStatus.CONFLICT, "품절된 메뉴가 포함되어 있습니다."),
	BELOW_MIN_ORDER_PRICE(HttpStatus.BAD_REQUEST, "최소 주문 금액보다 적습니다."),
	ORDER_CANNOT_CANCEL(HttpStatus.CONFLICT, "접수 상태의 주문만 취소할 수 있습니다."),
	DUPLICATE_ORDER_REQUEST(HttpStatus.CONFLICT, "이미 처리 중인 주문입니다."),
	INVALID_ORDER_STATUS(HttpStatus.CONFLICT, "현재 상태에서 변경할 수 없습니다."),
	ORDER_ALREADY_CHANGED(HttpStatus.CONFLICT, "주문 상태가 방금 변경되었습니다. 다시 확인해 주세요.");
	
	
	private final HttpStatus status;
    private final String message;

}
