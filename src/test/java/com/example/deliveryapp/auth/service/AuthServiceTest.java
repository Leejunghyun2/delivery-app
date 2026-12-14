package com.example.deliveryapp.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.deliveryapp.auth.dto.TokenResponse;
import com.example.deliveryapp.auth.repository.RefreshTokenRepository;
import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;
import com.example.deliveryapp.global.security.JwtProvider;
import com.example.deliveryapp.user.domain.Role;
import com.example.deliveryapp.user.domain.User;
import com.example.deliveryapp.user.repository.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtProvider jwtProvider;

	@Mock
	private RefreshTokenRepository refreshTokenRepository;

	@InjectMocks
	private AuthService authService;

	@Test
	@DisplayName("저장된 리프레시 토큰과 같으면 새 토큰을 발급하고 Redis를 새 값으로 덮어쓴다")
	void refresh_success() {
		User user = User.builder().id(1L).role(Role.CUSTOMER).build();

		given(jwtProvider.parseClaims("tokenA")).willReturn(refreshClaims(1L));
		given(refreshTokenRepository.findByUserId(1L)).willReturn(Optional.of("tokenA"));
		given(userRepository.findById(1L)).willReturn(Optional.of(user));
		given(jwtProvider.createAccessToken(1L, Role.CUSTOMER)).willReturn("newAccess");
		given(jwtProvider.createRefreshToken(1L)).willReturn("tokenB");
		given(jwtProvider.getRefreshTokenValiditySeconds()).willReturn(1209600L);

		TokenResponse response = authService.refresh("tokenA");

		assertThat(response.accessToken()).isEqualTo("newAccess");
		assertThat(response.refreshToken()).isEqualTo("tokenB");
		verify(refreshTokenRepository).save(1L, "tokenB", 1209600L);
	}

	@Test
	@DisplayName("이미 교체된 리프레시 토큰이 오면 저장된 토큰을 삭제하고 REFRESH_TOKEN_REUSED 예외가 발생한다")
	void refresh_reused() {
		given(jwtProvider.parseClaims("tokenA")).willReturn(refreshClaims(1L));
		given(refreshTokenRepository.findByUserId(1L)).willReturn(Optional.of("tokenB"));

		assertThatThrownBy(() -> authService.refresh("tokenA"))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode")
				.isEqualTo(ErrorCode.REFRESH_TOKEN_REUSED);

		verify(refreshTokenRepository).delete(1L);
		verify(jwtProvider, never()).createRefreshToken(any());
	}

	@Test
	@DisplayName("Redis에 리프레시 토큰이 없으면 INVALID_REFRESH_TOKEN 예외가 발생한다")
	void refresh_notSaved() {
		given(jwtProvider.parseClaims("tokenB")).willReturn(refreshClaims(1L));
		given(refreshTokenRepository.findByUserId(1L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> authService.refresh("tokenB"))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode")
				.isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);

		verify(refreshTokenRepository, never()).delete(any());
	}

	@Test
	@DisplayName("액세스 토큰으로 재발급을 요청하면 INVALID_REFRESH_TOKEN 예외가 발생한다")
	void refresh_withAccessToken() {
		Claims accessClaims = Jwts.claims()
				.subject("1")
				.add("type", "access")
				.build();
		given(jwtProvider.parseClaims("accessToken")).willReturn(accessClaims);

		assertThatThrownBy(() -> authService.refresh("accessToken"))
				.isInstanceOf(BusinessException.class)
				.extracting("errorCode")
				.isEqualTo(ErrorCode.INVALID_REFRESH_TOKEN);

		verify(refreshTokenRepository, never()).findByUserId(any());
	}

	private Claims refreshClaims(Long userId) {
		return Jwts.claims()
				.subject(String.valueOf(userId))
				.add("type", "refresh")
				.build();
	}
	
}
