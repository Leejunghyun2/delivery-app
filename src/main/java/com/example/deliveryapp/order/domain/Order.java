package com.example.deliveryapp.order.domain;

import java.util.ArrayList;
import java.util.List;

import com.example.deliveryapp.global.entity.BaseTimeEntity;
import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;
import com.example.deliveryapp.menu.domain.MenuItem;
import com.example.deliveryapp.store.domain.Store;
import com.example.deliveryapp.user.domain.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "orders", uniqueConstraints = @UniqueConstraint(
		name = "uk_orders_user_idempotency", columnNames = { "user_id", "idempotency_key" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseTimeEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", nullable = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "store_id", nullable = false)
	private Store store;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OrderStatus status;

	@Column(nullable = false)
	private int itemsPrice;

	@Column(nullable = false)
	private int deliveryFee;

	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<OrderItem> orderItems = new ArrayList<>();
	
	@Column(name = "idempotency_key", length = 36)
	private String idempotencyKey;
	
	@Version
	@Column(nullable = false)
	private long version;
	
	public Order(User user, Store store, String idempotencyKey) {
		if (!store.isOpen()) {
			throw new BusinessException(ErrorCode.STORE_CLOSED);
		}
		this.user = user;
		this.store = store;
		this.idempotencyKey = idempotencyKey;
		this.deliveryFee = store.getDeliveryFee();
		this.status = OrderStatus.ORDERED;
	}

	public void addItem(MenuItem menuItem, int quantity) {
		if (!menuItem.getStore().getId().equals(store.getId())) {
			throw new BusinessException(ErrorCode.MENU_NOT_IN_STORE);
		}
		if (menuItem.isSoldOut()) {
			throw new BusinessException(ErrorCode.MENU_SOLD_OUT);
		}
		OrderItem item = OrderItem.of(menuItem, quantity);
		orderItems.add(item);
		item.assignOrder(this);
		this.itemsPrice += item.getItemTotalPrice();
	}
	
	public boolean isOrderedBy(Long userId) {
		return user.getId().equals(userId);
	}

	public int getTotalPrice() {
		return itemsPrice + deliveryFee;
	}
	
	public void validateMinOrderPrice() {
		if (itemsPrice < store.getMinOrderPrice()) {
			throw new BusinessException(ErrorCode.BELOW_MIN_ORDER_PRICE);
		}
	}
	
	public void cancel() {
		if (status != OrderStatus.ORDERED) {
			throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
		}
		this.status = OrderStatus.CANCELED;
	}
	
	public void changeStatusByStore(OrderStatus next) {
		if (next == OrderStatus.CANCELED || !status.canChangeTo(next)) {
			throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
		}
		this.status = next;
	}
	
}
