package com.ixmak.caudal.domain;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class Account {

    private final UUID id;
    private final String ownerName;
    private Money balance;
    private AccountStatus status;

    public Account(UUID id, String ownerName, Money balance, AccountStatus status) {
        this.id = id;
        this.ownerName = ownerName;
        this.balance = balance;
        this.status = status;
    }

    public void freeze() {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot change from CLOSED to FROZEN");
        }

        status = AccountStatus.FROZEN;
    }

    public void close() {
        // if(this.status == AccountStatus.FROZEN) {
        //     //TRANSFER TO BANK GOVERMENT ACCT, this is how I did in a Credit Union, TODO transfer METHOD
        // }
        status = AccountStatus.CLOSED;
    }

    public void deposit(Money balance) {
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot deposit into a CLOSED account.");
        }
        if (status == AccountStatus.FROZEN) {
            status = AccountStatus.ACTIVE;
        }
        this.balance = this.balance.plus(balance);
    }

    public void withdraw(Money balance) {
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot withdraw from a CLOSED account.");
        }
        if (status == AccountStatus.FROZEN) {
            throw new IllegalStateException("Cannot withdraw from a FROZEN account.");
        }
        Money newBalance = this.balance.minus(balance); 
        if (newBalance.getAmount().compareTo(new BigDecimal("0.00")) < 0) {
            throw new IllegalArgumentException("Invalid amount, unavailable balance.");
        }
        this.balance = newBalance;
    }

    public Money getMoney() {
        return balance;
    }

    public AccountStatus getStatus() {
        return status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj == null || !(obj instanceof Account)) {
            return false;
        }
        Account account = (Account) obj;
        return id.equals(account.id);
    }
}
