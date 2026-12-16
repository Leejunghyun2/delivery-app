package com.example.deliveryapp.menu.domain;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.dsl.StringTemplate;

import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.annotations.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QMenuItem is a Querydsl query type for MenuItem
 */
@SuppressWarnings("this-escape")
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QMenuItem extends EntityPathBase<MenuItem> {

    private static final long serialVersionUID = 1522453503L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QMenuItem menuItem = new QMenuItem("menuItem");

    public final com.example.deliveryapp.global.entity.QBaseTimeEntity _super = new com.example.deliveryapp.global.entity.QBaseTimeEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final StringPath description = createString("description");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath name = createString("name");

    public final NumberPath<Integer> price = createNumber("price", Integer.class);

    public final EnumPath<MenuStatus> status = createEnum("status", MenuStatus.class);

    public final com.example.deliveryapp.store.domain.QStore store;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QMenuItem(String variable) {
        this(MenuItem.class, forVariable(variable), INITS);
    }

    public QMenuItem(Path<? extends MenuItem> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QMenuItem(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QMenuItem(PathMetadata metadata, PathInits inits) {
        this(MenuItem.class, metadata, inits);
    }

    public QMenuItem(Class<? extends MenuItem> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.store = inits.isInitialized("store") ? new com.example.deliveryapp.store.domain.QStore(forProperty("store"), inits.get("store")) : null;
    }

}

