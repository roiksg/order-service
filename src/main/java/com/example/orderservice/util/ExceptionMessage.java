package com.example.orderservice.util;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExceptionMessage {
    USER_NOT_FOUND_BY_ID("Пользователя с таким ID не существует"),
    ORDER_NOT_FOUND_BY_ID("Order с таким ID не существует"),
    ORDER_ITEM_NOT_FOUND_BY_ID("OrderItem с таким ID не существует"),
    ITEM_NOT_FOUND_BY_ID("Item с таким ID не существует");

    private final String description;
}
