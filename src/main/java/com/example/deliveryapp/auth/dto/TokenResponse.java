package com.example.deliveryapp.auth.dto;

public record TokenResponse(
		
		String accessToken,
		String refreshToken,
		String tokenType,
		long expiresIn
		
) {

}
