package com.hokte.MiniEcommerceApp.models.dto;

public record OrderItemRequest(
        int productId,
        int quantity
) {
}
