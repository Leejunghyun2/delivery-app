package com.example.deliveryapp.store.repository;

import static com.example.deliveryapp.store.domain.QStore.store;
import static com.example.deliveryapp.user.domain.QUser.user;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.util.StringUtils;

import com.example.deliveryapp.store.domain.Store;
import com.example.deliveryapp.store.domain.StoreStatus;
import com.example.deliveryapp.store.dto.StoreListItem;
import com.example.deliveryapp.store.dto.StoreSearchCond;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StoreRepositoryImpl implements StoreRepositoryCustom{
	
	private final JPAQueryFactory queryFactory;

	@Override
	public Page<Store> search(StoreSearchCond cond, Pageable pageable) {
		List<Store> content = queryFactory
				.selectFrom(store)
				.join(store.owner, user).fetchJoin()
				.where(
						nameContains(cond.name()),
						statusEq(cond.status()),
						minOrderPriceLoe(cond.maxMinOrderPrice()))
				.orderBy(store.createdAt.desc())
				.offset(pageable.getOffset())
				.limit(pageable.getPageSize())
				.fetch();

		JPAQuery<Long> countQuery = queryFactory
				.select(store.count())
				.from(store)
				.where(
						nameContains(cond.name()),
						statusEq(cond.status()),
						minOrderPriceLoe(cond.maxMinOrderPrice()));

		return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
	}
	
	@Override
	public Page<StoreListItem> searchList(StoreSearchCond cond, Pageable pageable) {
		List<StoreListItem> content = queryFactory
				.select(Projections.constructor(StoreListItem.class,
						store.id,
						store.name,
						user.name,
						store.minOrderPrice,
						store.deliveryFee,
						store.status,
						store.createdAt))
				.from(store)
				.join(store.owner, user)
				.where(
						nameContains(cond.name()),
						statusEq(cond.status()),
						minOrderPriceLoe(cond.maxMinOrderPrice()))
				.orderBy(store.createdAt.desc())
				.offset(pageable.getOffset())
				.limit(pageable.getPageSize())
				.fetch();

		JPAQuery<Long> countQuery = queryFactory
				.select(store.count())
				.from(store)
				.where(
						nameContains(cond.name()),
						statusEq(cond.status()),
						minOrderPriceLoe(cond.maxMinOrderPrice()));

		return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
	}
	
	@Override
	public List<StoreListItem> scroll(StoreSearchCond cond, Long lastId, int size) {
		return queryFactory
				.select(Projections.constructor(StoreListItem.class,
						store.id,
						store.name,
						user.name,
						store.minOrderPrice,
						store.deliveryFee,
						store.status,
						store.createdAt))
				.from(store)
				.join(store.owner, user)
				.where(
						idLt(lastId),
						nameContains(cond.name()),
						statusEq(cond.status()),
						minOrderPriceLoe(cond.maxMinOrderPrice()))
				.orderBy(store.id.desc())
				.limit(size + 1)
				.fetch();
	}

	private BooleanExpression idLt(Long lastId) {
		return lastId != null ? store.id.lt(lastId) : null;
	}

	private BooleanExpression nameContains(String name) {
		return StringUtils.hasText(name) ? store.name.contains(name) : null;
	}

	private BooleanExpression statusEq(StoreStatus status) {
		return status != null ? store.status.eq(status) : null;
	}

	private BooleanExpression minOrderPriceLoe(Integer price) {
		return price != null ? store.minOrderPrice.loe(price) : null;
	}
	
}
