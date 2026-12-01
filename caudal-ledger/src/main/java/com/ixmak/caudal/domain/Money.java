package com.ixmak.caudal.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

public class Money {
    private final BigDecimal amount;
    private final Currency currency;

    public Money(BigDecimal amount, Currency currency) {
        this.amount = amount.setScale(2, RoundingMode.HALF_EVEN);
        this.currency = currency;
    }

    public Money plus(Money money) {
        Objects.requireNonNull(money, "Money cannot be null");
        if (!money.currency.equals(this.currency)) {
            throw new IllegalArgumentException(
                    "Cannot add amounts with different currencies: " + this.currency + " vs " + money.currency);
        }

        return new Money(this.amount.add(money.amount), this.currency);
    }

    public Money minus(Money money) {
        Objects.requireNonNull(money, "Money cannot be null");
        if (!money.currency.equals(this.currency)) {
            throw new IllegalArgumentException(
                    "Cannot subtract amounts with different currencies: " + this.currency + " vs " + money.currency);
        }

        return new Money(this.amount.subtract(money.amount), this.currency);
    }

    public Money multiply(BigDecimal factor) {
        return new Money(this.amount.multiply(factor), this.currency);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public boolean isNegative() {
        if (this.getAmount().compareTo(new BigDecimal("0.00")) < 0) {
            return true;
        }
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || !(obj instanceof Money))
            return false;
        Money money = (Money) obj;
        return amount.equals(money.amount) && currency.equals(money.currency);
    }
}
