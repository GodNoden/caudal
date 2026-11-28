package com.ixmak.caudal.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Currency;

import org.junit.jupiter.api.Test;

public class MoneyTest {

    @Test
    void testSameAmountAndSameCurrencyEqualsSameObject() {
        assertEquals(new Money(new BigDecimal("10.00"), Currency.getInstance("USD")),
                new Money(new BigDecimal("10.00"), Currency.getInstance("USD")));
    }

    @Test
    void testNormalizeTwoDecimals() {
        assertEquals(new Money(new BigDecimal("10.00"), Currency.getInstance("USD")),
                new Money(new BigDecimal("10.0"), Currency.getInstance("USD")));
    }

    @Test
    void testPlus() {
        Money money1 = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));
        Money money2 = new Money(new BigDecimal("5.25"), Currency.getInstance("USD"));
        assertEquals(money1.plus(money2), new Money(new BigDecimal("15.25"), Currency.getInstance("USD")));
    }

    @Test
    void testPlusWithDifferentCurrency() {
        Money money1 = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));
        Money money2 = new Money(new BigDecimal("5.20"), Currency.getInstance("MXN"));
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            money1.plus(money2);
        });

        assertTrue(exception.getMessage().contains("Cannot add amounts with different currencies"));
    }

    @Test
    void testMinus() {
        Money money1 = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));
        Money money2 = new Money(new BigDecimal("6.00"), Currency.getInstance("USD"));

        assertEquals(money1.minus(money2), new Money(new BigDecimal("4.00"), Currency.getInstance("USD")));
    }

    @Test
    void testMinusWithDifferentCurrency() {
        Money money1 = new Money(new BigDecimal("15.00"), Currency.getInstance("USD"));
        Money money2 = new Money(new BigDecimal("1.00"), Currency.getInstance("EUR"));
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            money1.minus(money2);
        });

        assertTrue(exception.getMessage().contains("Cannot subtract amounts with different currencies"));
    }

    @Test
    void testMultiply() {
        Money money1 = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));

        assertEquals(money1.multiply(new BigDecimal("3.00")),
                new Money(new BigDecimal("30.00"), Currency.getInstance("USD")));
    }

    @Test
    void testMultiplyWithBankersRounding() {
        Money money1 = new Money(new BigDecimal("10.05"), Currency.getInstance("USD"));

        assertEquals(money1.multiply(new BigDecimal("0.5")),
                new Money(new BigDecimal("5.02"), Currency.getInstance("USD")));
    }

    @Test
    void testNegatives() {
        Money money1 = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));
        Money money2 = new Money(new BigDecimal("15.00"), Currency.getInstance("USD"));

        assertEquals(money1.minus(money2), new Money(new BigDecimal("-5.00"), Currency.getInstance("USD")));
    }
}
