package com.ixmak.caudal.domain;

import org.junit.jupiter.api.Test;

public class MoneyTest {

    @Test
    void testSameAmountAndSameCurrency() {
        assert new Money(10, "USD").equals(new Money(10, "USD"));
    }

    @Test
    void testNormalizeTwoDecimals() {
        if (!new Money(10.00, "USD").equals(new Money(10.0, "USD"))) {
            throw new AssertionError("Money should normalize two decimals");
        }
    }



}
