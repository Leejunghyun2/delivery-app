package com.example.deliveryapp.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliveryapp.auth.dto.LoginRequest;
import com.example.deliveryapp.auth.dto.TokenResponse;
import com.example.deliveryapp.auth.repository.RefreshTokenRepository;
import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;
import com.example.deliveryapp.global.security.JwtProvider;
import com.example.deliveryapp.user.domain.User;
import com.example.deliveryapp.user.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtProvider jwtProvider;
	private final RefreshTokenRepository refreshTokenRepository;

	
	public TokenResponse login(LoginRequest request) {
		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
		}
		
		return issueTokens(user);
	}
	
	public TokenResponse refresh(String refreshToken) {
		Claims claims = parseRefreshToken(refreshToken);
		Long userId = Long.valueOf(claims.getSubject());

		String savedToken = refreshTokenRepository.findByUserId(userId)
				.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

		if (!savedToken.equals(refreshToken)) {
			refreshTokenRepository.delete(userId);
			throw new BusinessException(ErrorCode.REFRESH_TOKEN_REUSED);
		}

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

		return issueTokens(user);
	}
	
	private Claims parseRefreshToken(String refreshToken) {
		try {
			Claims claims = jwtProvider.parseClaims(refreshToken);
			if (!"refresh".equals(claims.get("type", String.class))) {
				throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
			}
			return claims;
		} catch (JwtException | IllegalArgumentException e) {
			throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
		}
	}
	
	private TokenResponse issueTokens(User user) {
		String accessToken = jwtProvider.createAccessToken(user.getId(), user.getRole());
		String refreshToken = jwtProvider.createRefreshToken(user.getId());

		refreshTokenRepository.save(user.getId(), refreshToken, jwtProvider.getRefreshTokenValiditySeconds());

		return new TokenResponse(accessToken, refreshToken, "Bearer", jwtProvider.getAccessTokenValiditySeconds());
	}
	
	public void logout(Long userId) {
		refreshTokenRepository.delete(userId);
	}
	
}
