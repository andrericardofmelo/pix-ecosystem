package br.com.pix.common.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Money(BigDecimal amount, String currency) {

    public Money {
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        if (amount.scale() > 2) {
            amount = amount.setScale(2, RoundingMode.HALF_UP);
        }
    }

    public static Money brl(BigDecimal value) {
        return new Money(value, "BRL");
    }

    public static Money brl(String value) {
        return brl(new BigDecimal(value));
    }
}