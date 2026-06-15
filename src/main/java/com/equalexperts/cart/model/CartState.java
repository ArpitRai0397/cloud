package com.equalexperts.cart.model;

import java.util.List;

public class CartState {

    private final List<CartItem> items;
    private final TotalCartValue totals;

    public CartState(List<CartItem> items, TotalCartValue totals) {
        this.items = items;
        this.totals = totals;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public TotalCartValue getTotals() {
        return totals;
    }
}