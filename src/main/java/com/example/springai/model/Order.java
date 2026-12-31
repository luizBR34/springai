package com.example.springai.model;

public record Order(
        String orderId,
        String carrier,
        OrderStatus status,
        String userId,
        String userName
) {
}
