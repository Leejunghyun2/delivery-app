package com.example.deliveryapp.store.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.deliveryapp.store.domain.Store;

public interface StoreRepository extends JpaRepository<Store, Long>, StoreRepositoryCustom {
	
	@Query("select s from Store s join fetch s.owner")
	List<Store> findAllWithOwner();
	
	@Query(value = "select s from Store s join fetch s.owner",
			countQuery = "select count(s) from Store s")
	Page<Store> findPageWithOwner(Pageable pageable);
	
}
