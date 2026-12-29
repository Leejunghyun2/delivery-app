package com.example.deliveryapp.order.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderStatusTest {

	@ParameterizedTest
	@CsvSource({
			"ORDERED, ACCEPTED, true",
			"ORDERED, REJECTED, true",
			"ORDERED, CANCELED, true",
			"ACCEPTED, COOKING, true",
			"COOKING, DELIVERING, true",
			"DELIVERING, COMPLETED, true",
			"ORDERED, COMPLETED, false",
			"ACCEPTED, CANCELED, false",
			"COOKING, ORDERED, false",
			"COMPLETED, CANCELED, false"
	})
	@DisplayName("정해진 순서로만 상태를 바꿀 수 있다")
	void canChangeTo(OrderStatus from, OrderStatus to, boolean expected) {
		assertThat(from.canChangeTo(to)).isEqualTo(expected);
	}
}