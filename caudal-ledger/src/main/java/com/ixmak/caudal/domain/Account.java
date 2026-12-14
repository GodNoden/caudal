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
        // //TRANSFER TO BANK GOVERMENT ACCT, this is how I did in a Credit Union, TODO
        // transfer METHOD
        // }
        status = AccountStatus.CLOSED;
    }

    public void deposit(Money balance) {
        if (status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot deposit into a CLOSED account.");
        }
        if (status == AccountStatus.DORMANT) {
            status = AccountStatus.ACTIVE;
        }
        if (status == AccountStatus.FROZEN) {
            throw new IllegalStateException("Cannot deposit into a FROZEN account.");
        }
        if (balance.isNegative()) {
            throw new IllegalArgumentException("Invalid amount.");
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
        if (status == AccountStatus.DORMANT) {
            status = AccountStatus.ACTIVE;
        }
        if (balance.isNegative() || this.balance.minus(balance).isNegative()) {
            throw new IllegalArgumentException("Invalid amount.");
        }
        this.balance = this.balance.minus(balance);
    }

    public void unfreeze() {
        if (this.status == AccountStatus.CLOSED) {
            throw new IllegalStateException("Cannot unfreeze a CLOSED account.");
        } else if (this.status == AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is already ACTIVE.");
        }
        this.status = AccountStatus.ACTIVE;
    }

    public Money getBalance() {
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
