package com.ixmak.caudal.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.ixmak.caudal.domain.LedgerEntry.Direction;

public class Transfer {
    private final UUID id;
    private final Account origin;
    private final Account destiny;
    private final Money money;
    private static List<LedgerEntry> entries;

    private Transfer(UUID id, Account origin, Account destiny, Money money) {
        this.id = id;
        this.origin = origin;
        this.destiny = destiny;
        this.money = money;
    }

    public static Transfer create(Account origin, Account destiny, Money money) {

        if (origin.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Origin account is " + origin.getStatus());
        } else if (destiny.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Destiny account is " + destiny.getStatus());
        } else if (origin.equals(destiny)) {
            throw new IllegalArgumentException("Both accounts are the same.");
        } else if (money.isNegative()) {
            throw new IllegalArgumentException("Money ammount is an invalid quantity");
        }
        
        UUID id = UUID.randomUUID();
        LocalDateTime occurredAt = LocalDateTime.now();

        LedgerEntry ledgerOrigin = new LedgerEntry(origin, Direction.DEBIT, money, id, occurredAt);
        LedgerEntry ledgerDestiny = new LedgerEntry(destiny, Direction.CREDIT, money, id, occurredAt);
        entries.add(ledgerOrigin);
        entries.add(ledgerDestiny);

        Money zeroSum = ledgerOrigin.getMoney().minus(ledgerDestiny.getMoney());

        if (zeroSum.getAmount().compareTo(BigDecimal.ZERO) != 0) {
            throw new IllegalStateException ("Amounts doesn't match");
        }
        return new Transfer(id, origin, destiny, money);
    }

    public void transfer() {
        origin.withdraw(money);
        destiny.deposit(money);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        } else if (obj == null || !(obj instanceof Transfer)) {
            return false;
        }
        Transfer transfer = (Transfer) obj;
        return id.equals(transfer.id);
    }
}
