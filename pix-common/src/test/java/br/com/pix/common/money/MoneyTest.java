package br.com.pix.common.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MoneyTest {

    @Test
    void roundsScaleToTwo() {
        Money money = Money.brl(new BigDecimal("10.556"));
        assertEquals(new BigDecimal("10.56"), money.amount());
        assertEquals("BRL", money.currency());
    }
}