package com.ixmak.caudal.domain;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class LedgerEntry {

    private final Account accountId;

    public enum Direction {
        CREDIT,
        DEBIT
    }

    private final Direction direction;
    private final Money money;
    private final UUID transferId;
    private final LocalDateTime occurredAt;

    public LedgerEntry(Account accountId, Direction direction, Money money, UUID transferId,
            LocalDateTime occurredAt) {
        this.accountId = accountId;
        this.direction = direction;
        this.money = money;
        this.transferId = transferId;
        this.occurredAt = occurredAt;
    }

    public Account getAccountId() {
        return accountId;
    }

    public Direction getDirection() {
        return direction;
    }

    public Money getMoney() {
        return money;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public UUID getTransferId() {
        return transferId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountId);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        } else if (obj == null || !(obj instanceof LedgerEntry)) {
            return false;
        }
        LedgerEntry ledgerEntry = (LedgerEntry) obj;
        return accountId.equals(ledgerEntry.accountId);
    }
}
