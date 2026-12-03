package com.example.deliveryapp.coupon.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import com.example.deliveryapp.coupon.domain.Coupon;
import com.example.deliveryapp.coupon.repository.CouponRedisRepository;
import com.example.deliveryapp.coupon.repository.CouponRepository;
import com.example.deliveryapp.coupon.repository.UserCouponRepository;
import com.example.deliveryapp.support.TestcontainersConfig;
import com.example.deliveryapp.user.domain.Role;
import com.example.deliveryapp.user.domain.User;
import com.example.deliveryapp.user.repository.UserRepository;

@SpringBootTest
@Import(TestcontainersConfig.class)
public class CouponConcurrencyTest {
	
	private static final int COUPON_QUANTITY = 100;
	private static final int USER_COUNT = 200;
	
	@Autowired
	private CouponService couponService;

	@Autowired
	private CouponRedisRepository couponRedisRepository;
	
	@Autowired
	private CouponRepository couponRepository;

	@Autowired
	private UserCouponRepository userCouponRepository;

	@Autowired
	private UserRepository userRepository;
	
	private Long couponId;
	private final List<Long> userIds = new ArrayList<>();
	
	@Test
	@DisplayName("쿠폰 100장에 200명이 동시에 요청하면 정확히 100명만 발급받아야 한다")
	void issue_concurrently() throws InterruptedException {
		// given
		ExecutorService executorService = Executors.newFixedThreadPool(32);
		CountDownLatch latch = new CountDownLatch(USER_COUNT);
		AtomicInteger successCount = new AtomicInteger();
		AtomicInteger failCount = new AtomicInteger();
		Map<String, Integer> failReasons = new ConcurrentHashMap<>();

		// when
		for (Long userId : userIds) {
			executorService.submit(() -> {
				try {
					couponService.issue(couponId, userId);
					successCount.incrementAndGet();
				} catch (Exception e) {
					failCount.incrementAndGet();
					failReasons.merge(e.getClass().getSimpleName(), 1, Integer::sum);
				} finally {
					latch.countDown();
				}
			});
		}
		latch.await();
		executorService.shutdown();

		// then
		Coupon coupon = couponRepository.findById(couponId).orElseThrow();
		long issuedCount = userCouponRepository.countByCouponId(couponId);

		System.out.println("===== 성공: " + successCount.get() + ", 실패: " + failCount.get());
		System.out.println("===== 실패 원인: " + failReasons);
		System.out.println("===== issuedQuantity: " + coupon.getIssuedQuantity()
				+ ", 실제 발급 내역: " + issuedCount);

		assertThat(issuedCount).isEqualTo(COUPON_QUANTITY);
		assertThat(coupon.getIssuedQuantity()).isEqualTo(COUPON_QUANTITY);
	}
	
	@Test
	@DisplayName("쿠폰 100장에 200명이 동시에 요청하면 정확히 100명만 발급받아야 한다")
	void issueWithRedis_concurrently() throws InterruptedException {
		// given
		ExecutorService executorService = Executors.newFixedThreadPool(32);
		CountDownLatch latch = new CountDownLatch(USER_COUNT);
		AtomicInteger successCount = new AtomicInteger();
		AtomicInteger failCount = new AtomicInteger();
		Map<String, Integer> failReasons = new ConcurrentHashMap<>();

		// when
		for (Long userId : userIds) {
			executorService.submit(() -> {
				try {
					couponService.issueWithRedis(couponId, userId);
					successCount.incrementAndGet();
				} catch (Exception e) {
					failCount.incrementAndGet();
					failReasons.merge(e.getClass().getSimpleName(), 1, Integer::sum);
				} finally {
					latch.countDown();
				}
			});
		}
		latch.await();
		executorService.shutdown();

		// then
		Coupon coupon = couponRepository.findById(couponId).orElseThrow();
		long issuedCount = userCouponRepository.countByCouponId(couponId);

		System.out.println("===== 성공: " + successCount.get() + ", 실패: " + failCount.get());
		System.out.println("===== 실패 원인: " + failReasons);

		assertThat(issuedCount).isEqualTo(COUPON_QUANTITY);
	}

	
	@BeforeEach
	void setUp() {
		Coupon coupon = couponRepository.save(Coupon.builder()
				.name("선착순 치킨 쿠폰")
				.discountAmount(3000)
				.totalQuantity(COUPON_QUANTITY)
				.build());
		couponId = coupon.getId();

		for (int i = 0; i < USER_COUNT; i++) {
			User user = userRepository.save(User.builder()
					.email("user" + i + "@test.com")
					.password("password123")
					.name("user" + i)
					.phone("010-0000-0000")
					.role(Role.CUSTOMER)
					.build());
			userIds.add(user.getId());
		}
	}

	@AfterEach
	void tearDown() {
		couponRedisRepository.clear(couponId);
		userCouponRepository.deleteAll();
		couponRepository.deleteAll();
		userRepository.deleteAll();
	}
	
}
