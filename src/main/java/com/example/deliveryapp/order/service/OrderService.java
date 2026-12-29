package com.example.deliveryapp.order.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.deliveryapp.global.exception.BusinessException;
import com.example.deliveryapp.global.exception.ErrorCode;
import com.example.deliveryapp.global.response.PageResponse;
import com.example.deliveryapp.menu.domain.MenuItem;
import com.example.deliveryapp.menu.repository.MenuItemRepository;
import com.example.deliveryapp.order.domain.Order;
import com.example.deliveryapp.order.dto.OrderCreateRequest;
import com.example.deliveryapp.order.dto.OrderCreateRequest.OrderItemRequest;
import com.example.deliveryapp.order.dto.OrderResponse;
import com.example.deliveryapp.order.dto.OrderStatusUpdateRequest;
import com.example.deliveryapp.order.repository.OrderRepository;
import com.example.deliveryapp.store.domain.Store;
import com.example.deliveryapp.store.repository.StoreRepository;
import com.example.deliveryapp.user.domain.User;
import com.example.deliveryapp.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

	private final OrderRepository orderRepository;
	private final UserRepository userRepository;
	private final StoreRepository storeRepository;
	private final MenuItemRepository menuItemRepository;

	@Transactional
	public OrderResponse create(Long userId, String idempotencyKey, OrderCreateRequest request) {
		Optional<Order> existing = orderRepository.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
		if (existing.isPresent()) {
			return OrderResponse.from(existing.get());
		}
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
		Store store = storeRepository.findById(request.storeId())
				.orElseThrow(() -> new BusinessException(ErrorCode.STORE_NOT_FOUND));

		List<Long> menuIds = request.items().stream()
				.map(OrderItemRequest::menuId)
				.distinct()
				.toList();
		Map<Long, MenuItem> menus = menuItemRepository.findAllById(menuIds).stream()
				.collect(Collectors.toMap(MenuItem::getId, Function.identity()));
		if (menus.size() != menuIds.size()) {
			throw new BusinessException(ErrorCode.MENU_NOT_FOUND);
		}

		Order order = new Order(user, store, idempotencyKey);
		for (OrderItemRequest item : request.items()) {
			order.addItem(menus.get(item.menuId()), item.quantity());
		}
		order.validateMinOrderPrice();

		try {
			orderRepository.save(order);
		} catch (DataIntegrityViolationException e) {
			throw new BusinessException(ErrorCode.DUPLICATE_ORDER_REQUEST);
		}
		return OrderResponse.from(order);
	}
	
	public OrderResponse findMyOrder(Long userId, Long orderId) {
		return OrderResponse.from(getMyOrder(userId, orderId));
	}

	@Transactional
	public OrderResponse cancel(Long userId, Long orderId) {
		Order order = getMyOrder(userId, orderId);
		order.cancel();
		return OrderResponse.from(order);
	}
	
	@Transactional
	public OrderResponse changeStatus(Long ownerId, Long orderId, OrderStatusUpdateRequest request) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
		if (!order.getStore().isOwnedBy(ownerId)) {
			throw new BusinessException(ErrorCode.FORBIDDEN_STORE_ACCESS);
		}
		order.changeStatusByStore(request.status());
		return OrderResponse.from(order);
	}

	private Order getMyOrder(Long userId, Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
		if (!order.isOrderedBy(userId)) {
			throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
		}
		return order;
	}

	public PageResponse<OrderResponse> findMyOrders(Long userId, Pageable pageable) {
		return PageResponse.from(orderRepository.findByUserId(userId, pageable).map(OrderResponse::from));
	}
}