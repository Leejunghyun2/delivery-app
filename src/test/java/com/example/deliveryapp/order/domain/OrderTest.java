package com.example.deliveryapp.order.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;
import com.example.deliveryapp.menu.domain.MenuItem;
import com.example.deliveryapp.store.domain.Store;
import com.example.deliveryapp.user.domain.User;

class OrderTest {

	private Store store;
	private Order order;

	@BeforeEach
	void setUp() {
		User user = User.builder().id(1L).build();
		store = Store.builder().id(1L).minOrderPrice(15000).deliveryFee(3000).build();
		order = new Order(user, store, "test-key");
	}

	private MenuItem menu(int price) {
		return MenuItem.builder().id(1L).store(store).name("치킨").price(price).build();
	}

	@Test
	@DisplayName("총액은 메뉴 가격 x 수량에 배달비를 더한 값이다")
	void totalPrice() {
		order.addItem(menu(19000), 2);

		assertThat(order.getItemsPrice()).isEqualTo(38000);
		assertThat(order.getTotalPrice()).isEqualTo(41000);
	}

	@Test
	@DisplayName("최소 주문 금액보다 적으면 예외가 발생한다")
	void belowMinOrderPrice() {
		order.addItem(menu(14999), 1);

		assertThatThrownBy(() -> order.validateMinOrderPrice())
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", ErrorCode.BELOW_MIN_ORDER_PRICE);
	}

	@Test
	@DisplayName("최소 주문 금액과 같으면 통과한다")
	void exactlyMinOrderPrice() {
		order.addItem(menu(15000), 1);

		assertThatCode(() -> order.validateMinOrderPrice()).doesNotThrowAnyException();
	}

	@Test
	@DisplayName("접수 상태의 주문을 취소하면 CANCELED가 된다")
	void cancel() {
		order.cancel();

		assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELED);
	}

	@Test
	@DisplayName("이미 취소한 주문은 다시 취소할 수 없다")
	void cancelTwice() {
		order.cancel();

		assertThatThrownBy(() -> order.cancel())
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", ErrorCode.ORDER_CANNOT_CANCEL);
	}
	
	@Test
	@DisplayName("품절된 메뉴를 담으면 예외가 발생한다")
	void soldOutMenu() {
		MenuItem soldOut = menu(19000);
		soldOut.soldOut();

		assertThatThrownBy(() -> order.addItem(soldOut, 1))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", ErrorCode.MENU_SOLD_OUT);
	}
	@Test
	@DisplayName("가게는 접수된 주문을 수락할 수 있다")
	void acceptByStore() {
		order.changeStatusByStore(OrderStatus.ACCEPTED);

		assertThat(order.getStatus()).isEqualTo(OrderStatus.ACCEPTED);
	}

	@Test
	@DisplayName("가게는 주문을 고객 취소로 바꿀 수 없다")
	void storeCannotCancel() {
		assertThatThrownBy(() -> order.changeStatusByStore(OrderStatus.CANCELED))
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS);
	}

	@Test
	@DisplayName("가게가 수락한 주문은 고객이 취소할 수 없다")
	void cannotCancelAfterAccepted() {
		order.changeStatusByStore(OrderStatus.ACCEPTED);

		assertThatThrownBy(() -> order.cancel())
				.isInstanceOf(BusinessException.class)
				.hasFieldOrPropertyWithValue("errorCode", ErrorCode.ORDER_CANNOT_CANCEL);
	}
	
}