package com.example.deliveryapp.store.controller;

import java.net.URI;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.deliveryapp.global.response.PageResponse;
import com.example.deliveryapp.global.response.ScrollResponse;
import com.example.deliveryapp.store.dto.StoreCreateRequest;
import com.example.deliveryapp.store.dto.StoreListItem;
import com.example.deliveryapp.store.dto.StoreResponse;
import com.example.deliveryapp.store.dto.StoreSearchCond;
import com.example.deliveryapp.store.service.StoreService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreController {

	private final StoreService storeService;

	@PostMapping
	public ResponseEntity<StoreResponse> create(@AuthenticationPrincipal Long userId,
			@Valid @RequestBody StoreCreateRequest request) {
		StoreResponse response = storeService.create(userId, request);
		return ResponseEntity.created(URI.create("/api/stores/" + response.id())).body(response);
	}

	@GetMapping("/{id}")
	public ResponseEntity<StoreResponse> getStore(@PathVariable Long id) {
		return ResponseEntity.ok(storeService.findById(id));
	}

	@GetMapping
	public ResponseEntity<PageResponse<StoreResponse>> getStores(
		@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return ResponseEntity.ok(storeService.findAll(pageable));
	}
	
	@GetMapping("/search-list")
	public ResponseEntity<PageResponse<StoreListItem>> searchList(
			@ModelAttribute StoreSearchCond cond,
			@PageableDefault(size = 20) Pageable pageable) {
		return ResponseEntity.ok(storeService.searchList(cond, pageable));
	}
	
	@GetMapping("/search")
	public ResponseEntity<PageResponse<StoreResponse>> search(
			@ModelAttribute StoreSearchCond cond,
			@PageableDefault(size = 20) Pageable pageable) {
		return ResponseEntity.ok(storeService.search(cond, pageable));
	}

	@GetMapping("/scroll")
	public ResponseEntity<ScrollResponse<StoreListItem>> scroll(
			@ModelAttribute StoreSearchCond cond,
			@RequestParam(required = false) Long lastId,
			@RequestParam(defaultValue = "20") int size) {
		return ResponseEntity.ok(storeService.scroll(cond, lastId, size));
	}
	
}
