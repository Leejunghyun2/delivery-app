package com.example.deliveryapp.order.domain;

import com.example.deliveryapp.menu.domain.MenuItem;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "order_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "order_id", nullable = false)
	private Order order;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "menu_id", nullable = false)
	private MenuItem menuItem;

	@Column(nullable = false, length = 100)
	private String menuName;

	@Column(nullable = false)
	private int menuPrice;

	@Column(nullable = false)
	private int quantity;

	public static OrderItem of(MenuItem menuItem, int quantity) {
		OrderItem item = new OrderItem();
		item.menuItem = menuItem;
		item.menuName = menuItem.getName();
		item.menuPrice = menuItem.getPrice();
		item.quantity = quantity;
		return item;
	}

	void assignOrder(Order order) {
		this.order = order;
	}

	public int getItemTotalPrice() {
		return menuPrice * quantity;
	}
	
}
