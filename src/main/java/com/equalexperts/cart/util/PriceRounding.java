package com.equalexperts.cart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class PriceRounding {

    public PriceRounding() {
    }

    public static BigDecimal round(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
