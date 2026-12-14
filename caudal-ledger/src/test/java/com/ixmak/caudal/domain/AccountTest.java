package com.ixmak.caudal.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.UUID;

import org.junit.jupiter.api.Test;

public class AccountTest {

    @Test
    void testFreeze() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);
        account.freeze();
        assertEquals(account.getStatus(), AccountStatus.FROZEN);
    }

    @Test
    void testClose() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);
        account.close();
        assertEquals(account.getStatus(), AccountStatus.CLOSED);
    }

    @Test
    void testFromClosedToFrozen() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.CLOSED);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.freeze();
        });

        assertEquals("Cannot change from CLOSED to FROZEN", exception.getMessage());
    }

    @Test
    void testFromFrozenToClosed() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.FROZEN);
        account.close();
        // assertTrue(account.getMoney().getAmount().equals(new BigDecimal("0.00")));
        assertEquals(account.getStatus(), AccountStatus.CLOSED);
    }

    @Test
    void testWithdraw() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        account.withdraw((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));

        assertTrue(account.getBalance().getAmount().equals(new BigDecimal("90.00")));
    }

    @Test
    void testDeposit() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        account.deposit((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));

        assertTrue(account.getBalance().getAmount().equals(new BigDecimal("110.00")));
    }

    @Test
    void withdrawFromClosedAccount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.CLOSED);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.withdraw((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));
        });

        assertEquals("Cannot withdraw from a CLOSED account.", exception.getMessage());
    }

    @Test
    void withdrawFromFrozenAccount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.FROZEN);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.withdraw((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));
        });

        assertEquals("Cannot withdraw from a FROZEN account.", exception.getMessage());
    }

    @Test
    void depositToFrozenAccount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.FROZEN);
        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.deposit((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));
        });

        assertEquals("Cannot deposit into a FROZEN account.", exception.getMessage());
    }

    @Test
    void depositToClosedAccount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.CLOSED);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.deposit(new Money(new BigDecimal("10.00"), Currency.getInstance("USD")));
        });

        assertEquals("Cannot deposit into a CLOSED account.", exception.getMessage());
    }

    @Test
    void withdrawMoreThanAvailable() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("10.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw((new Money(new BigDecimal("15.00"), Currency.getInstance("USD"))));
        });

        assertEquals("Invalid amount.", exception.getMessage());
    }

    @Test
    void depositDifferentCurrency() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("10.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            account.deposit(((new Money(new BigDecimal("15.00"), Currency.getInstance("MXN")))));
        });

        assertEquals("Cannot add amounts with different currencies: USD vs MXN", exception.getMessage());

    }

    @Test
    void withDrawDifferentCurrency() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw((((new Money(new BigDecimal("15.00"), Currency.getInstance("MXN"))))));
        });

        assertEquals("Cannot subtract amounts with different currencies: USD vs MXN", exception.getMessage());

    }

    @Test
    void testSameIdIsSameAccountEvenWithDifferentBalance() {
        UUID id = UUID.randomUUID();
        Account account1 = new Account(id, "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);
        Account account2 = new Account(id, "John",
                new Money(new BigDecimal("50.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);
        assertEquals(account1, account2);
    }

    @Test
    void testDepositWithNegativeAmount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            account.deposit(((new Money(new BigDecimal("-10.00"), Currency.getInstance("USD")))));
        });

        assertEquals("Invalid amount.", exception.getMessage());
    }

    @Test
    void testWithdrawWithNegativeAmount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            account.withdraw((new Money(new BigDecimal("-10.00"), Currency.getInstance("USD"))));
        });

        assertEquals("Invalid amount.", exception.getMessage());
    }

    @Test
    void depositToDormanAccount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.DORMANT);

        account.deposit((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));

        assertEquals(account.getStatus(), AccountStatus.ACTIVE);
    }

    @Test
    void withdrawFromDormantAccount() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.DORMANT);

        account.withdraw((new Money(new BigDecimal("10.00"), Currency.getInstance("USD"))));

        assertEquals(account.getStatus(), AccountStatus.ACTIVE);
    }

    @Test
    void unfreezeFrozen() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.FROZEN);
        account.unfreeze();
        assertEquals(account.getStatus(), AccountStatus.ACTIVE);

    }

    @Test
    void unfreezeActive() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.ACTIVE);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.unfreeze();
        });

        assertEquals(account.getStatus(), AccountStatus.ACTIVE);
        assertEquals("Account is already ACTIVE.", exception.getMessage());
    }

    @Test
    void unfreezeClosed() {
        Account account = new Account(UUID.randomUUID(), "John",
                new Money(new BigDecimal("100.00"), Currency.getInstance("USD")),
                AccountStatus.CLOSED);

        Exception exception = assertThrows(IllegalStateException.class, () -> {
            account.unfreeze();
        });

        assertEquals(account.getStatus(), AccountStatus.CLOSED);
        assertEquals("Cannot unfreeze a CLOSED account.", exception.getMessage());
    }
}
