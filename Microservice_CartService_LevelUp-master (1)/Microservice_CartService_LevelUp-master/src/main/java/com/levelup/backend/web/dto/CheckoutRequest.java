package com.levelup.backend.web.dto;

import java.util.List;
import com.levelup.backend.web.dto.CartDtos.CartItemDto;

public class CheckoutRequest {

    private Long userId;
    private List<CartItemDto> cartItems;
    private Double total;

    public CheckoutRequest() {}

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<CartItemDto> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItemDto> cartItems) {
        this.cartItems = cartItems;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

}