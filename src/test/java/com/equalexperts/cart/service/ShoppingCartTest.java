package com.equalexperts.cart.service;



import com.equalexperts.cart.model.CartState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.equalexperts.cart.model.Product;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ShoppingCartTest {

    private PriceApiClient priceApiClient;
    private ShoppingCart cart;

    @BeforeEach
    void setup() {
        priceApiClient = mock(PriceApiClient.class);
        cart = new ShoppingCart(priceApiClient);
    }

    // -------------------------
    // POSITIVE CASES
    // -------------------------

    @Test
    void shouldAddSingleProduct() {

        when(priceApiClient.getProduct("cornflakes"))
                .thenReturn(new Product("cornflakes", new BigDecimal("2.52")));

        cart.add("cornflakes", 1);

        CartState state = cart.getCartState();

        assertEquals(1, state.getItems().size());
        assertEquals("cornflakes", state.getItems().get(0).getProduct().getProductName());
        assertEquals(1, state.getItems().get(0).getQuantity());

        assertEquals(new BigDecimal("2.52"), state.getTotals().getSubtotal());
        assertEquals(new BigDecimal("0.32"), state.getTotals().getTax());
        assertEquals(new BigDecimal("2.84"), state.getTotals().getTotal());
    }

    @Test
    void shouldAccumulateSameProductQuantity() {

        when(priceApiClient.getProduct("cornflakes"))
                .thenReturn(new Product("cornflakes", new BigDecimal("2.52")));

        cart.add("cornflakes", 1);
        cart.add("cornflakes", 2);

        CartState state = cart.getCartState();

        assertEquals(1, state.getItems().size());
        assertEquals(3, state.getItems().get(0).getQuantity());

        assertEquals(new BigDecimal("7.56"), state.getTotals().getSubtotal());
        assertEquals(new BigDecimal("0.95"), state.getTotals().getTax());
        assertEquals(new BigDecimal("8.51"), state.getTotals().getTotal());
    }

    @Test
    void shouldCalculateMultipleProducts() {

        when(priceApiClient.getProduct("cornflakes"))
                .thenReturn(new Product("cornflakes", new BigDecimal("2.52")));

        when(priceApiClient.getProduct("weetabix"))
                .thenReturn(new Product("weetabix", new BigDecimal("9.98")));

        cart.add("cornflakes", 2);
        cart.add("weetabix", 1);

        CartState state = cart.getCartState();

        assertEquals(2, state.getItems().size());

        assertEquals(new BigDecimal("15.02"), state.getTotals().getSubtotal());
        assertEquals(new BigDecimal("1.88"), state.getTotals().getTax());
        assertEquals(new BigDecimal("16.90"), state.getTotals().getTotal());
    }

    @Test
    void shouldReturnEmptyCartStateForEmptyCart() {

        CartState state = cart.getCartState();

        assertEquals(0, state.getItems().size());

        assertEquals(new BigDecimal("0.00"), state.getTotals().getSubtotal());
        assertEquals(new BigDecimal("0.00"), state.getTotals().getTax());
        assertEquals(new BigDecimal("0.00"), state.getTotals().getTotal());
    }

    // -------------------------
    // NEGATIVE TESTS
    // -------------------------

    @Test
    void shouldThrowExceptionWhenQuantityIsZero() {

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> cart.add("cornflakes", 0)
        );

        assertEquals("Quantity must be greater than 0", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenQuantityIsNegative() {

        assertThrows(
                IllegalArgumentException.class,
                () -> cart.add("cornflakes", -5)
        );
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(priceApiClient.getProduct("invalid"))
                .thenThrow(new RuntimeException("Product not found"));

        assertThrows(
                RuntimeException.class,
                () -> cart.add("invalid", 1)
        );
    }

    // -------------------------
    // EDGE CASES
    // -------------------------

    @Test
    void shouldHandleLargeQuantity() {

        when(priceApiClient.getProduct("cornflakes"))
                .thenReturn(new Product("cornflakes", new BigDecimal("2.52")));

        cart.add("cornflakes", 10000);

        CartState state = cart.getCartState();

        assertTrue(state.getTotals().getSubtotal().compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void shouldMaintainRoundingPrecision() {

        when(priceApiClient.getProduct("test"))
                .thenReturn(new Product("test", new BigDecimal("1.333")));

        cart.add("test", 1);

        CartState state = cart.getCartState();

        assertEquals(new BigDecimal("1.33"), state.getTotals().getSubtotal());
    }
}