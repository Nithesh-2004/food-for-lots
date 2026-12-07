package com.example.foodforlots.data.local;

public class CartItemWithProduct {
    public CartItem cartItem;
    public Product product;

    public CartItemWithProduct(CartItem cartItem, Product product) {
        this.cartItem = cartItem;
        this.product = product;
    }
}
