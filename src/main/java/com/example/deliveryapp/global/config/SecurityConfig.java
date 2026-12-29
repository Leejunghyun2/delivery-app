package com.example.deliveryapp.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.example.deliveryapp.global.security.JwtAuthenticationFilter;
import com.example.deliveryapp.global.security.JwtProvider;
import com.example.deliveryapp.global.security.SecurityErrorHandler;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final JwtProvider jwtProvider;
	private final SecurityErrorHandler securityErrorHandler;
	
	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.csrf(csrf -> csrf.disable())
			.formLogin(form -> form.disable())
			.httpBasic(basic -> basic.disable())
			.sessionManagement(session -> session
					.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.exceptionHandling(exception -> exception
					.authenticationEntryPoint(securityErrorHandler)
					.accessDeniedHandler(securityErrorHandler))
			.authorizeHttpRequests(auth -> auth
					.requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
					.requestMatchers(HttpMethod.POST, "/api/users", "/api/auth/login", "/api/auth/refresh").permitAll()
					.requestMatchers(HttpMethod.GET, "/api/stores/**", "/api/menus/**", "/api/coupons/**").permitAll()
					.requestMatchers(HttpMethod.POST, "/api/stores", "/api/stores/*/menus").hasRole("OWNER")
					.requestMatchers(HttpMethod.PUT, "/api/menus/**").hasRole("OWNER")
					.requestMatchers(HttpMethod.PATCH, "/api/menus/**").hasRole("OWNER")
					.requestMatchers(HttpMethod.PATCH, "/api/orders/*/status").hasRole("OWNER")
					.anyRequest().authenticated())
					.addFilterBefore(new JwtAuthenticationFilter(jwtProvider),
					UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}
	
	@Bean
	UserDetailsService userDetailsService() {
		return username -> {
			throw new UsernameNotFoundException("JWT 인증만 사용합니다.");
		};
	}
	
}
