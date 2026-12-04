package com.example.deliveryapp.auth.dto;

public record TokenResponse(
		
		String accessToken,
		String tokenType,
		long expiresIn
		
) {

}
