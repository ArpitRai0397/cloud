package com.equalexperts.cart.service;

import com.equalexperts.cart.model.CartItem;
import com.equalexperts.cart.model.CartState;
import com.equalexperts.cart.model.TotalCartValue;
import com.equalexperts.cart.model.Product;
import com.equalexperts.cart.util.PriceRounding;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ShoppingCart {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.125");

    private final PriceApiClient priceApiClient;
    private final Map<String, CartItem> items = new LinkedHashMap<>();

    public ShoppingCart(PriceApiClient priceApiClient) {
        this.priceApiClient = priceApiClient;
    }

    public void add(String productName, int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        CartItem existing = items.get(productName);

        if (existing != null) {
            existing.addQuantity(quantity);
            return;
        }

        Product product = priceApiClient.getProduct(productName);
        items.put(productName, new CartItem(product, quantity));
    }

    public CartState getCartState() {

        List<CartItem> snapshotItems = new ArrayList<>(items.values());

        BigDecimal subtotal = snapshotItems.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        subtotal = PriceRounding.round(subtotal);

        BigDecimal tax = PriceRounding.round(subtotal.multiply(TAX_RATE));
        BigDecimal total = PriceRounding.round(subtotal.add(tax));

        TotalCartValue totals = new TotalCartValue(subtotal, tax, total);

        return new CartState(snapshotItems, totals);
    }
}
