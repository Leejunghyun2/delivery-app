package com.example.deliveryapp.store.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.example.deliveryapp.store.domain.Store;
import com.example.deliveryapp.store.dto.StoreListItem;
import com.example.deliveryapp.store.dto.StoreSearchCond;

public interface StoreRepositoryCustom {

	Page<Store> search(StoreSearchCond cond, Pageable pageable);
	
	Page<StoreListItem> searchList(StoreSearchCond cond, Pageable pageable);
	
	List<StoreListItem> scroll(StoreSearchCond cond, Long lastId, int size);
}
