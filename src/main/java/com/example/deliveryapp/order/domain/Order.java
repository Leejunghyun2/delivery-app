package com.example.deliveryapp.order.domain;

import java.util.ArrayList;
import java.util.List;

import com.example.deliveryapp.global.entity.BaseTimeEntity;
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
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Entity
@Table(name = "orders")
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

	public Order(User user, Store store) {
		this.user = user;
		this.store = store;
		this.deliveryFee = store.getDeliveryFee();
		this.status = OrderStatus.ORDERED;
	}

	public void addItem(OrderItem item) {
		orderItems.add(item);
		item.assignOrder(this);
		this.itemsPrice += item.getItemTotalPrice();
	}

	public int getTotalPrice() {
		return itemsPrice + deliveryFee;
	}
	
}
