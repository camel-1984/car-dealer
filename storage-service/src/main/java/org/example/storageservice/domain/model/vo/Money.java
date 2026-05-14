package org.example.storageservice.domain.model.vo;

import org.example.storageservice.domain.exception.InsufficientFundsException;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record Money(BigDecimal amount, Currency currency) {

    public Money {
        Objects.requireNonNull(amount, "null amount");
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("нет денег");
        }
        Objects.requireNonNull(currency, "null currency");
    }

    public Money add(Money other) {
        Objects.requireNonNull(other, "other money is null");
        if (!other.currency().equals(this.currency)) {
            throw new IllegalArgumentException("разная валюта");
        }

        return new Money(this.amount.add(other.amount), currency);
    }

    public Money subtract(Money other) {
        Objects.requireNonNull(other, "other money is null");
        if (!other.currency().equals(this.currency)){
            throw new IllegalArgumentException("разная валюта");
        }
        if (this.amount.subtract(other.amount).compareTo(BigDecimal.ZERO) < 0 ){
            throw new InsufficientFundsException("нет денег");

        }
        return new Money(this.amount.subtract(other.amount), currency);
    }

    public boolean isGreater(Money other) {
        return this.amount.compareTo(other.amount) > 0;
    }

    public boolean isSmaller(Money other) {
        return this.amount.compareTo(other.amount) < 0;
    }

    public boolean isEqual(Money other) {
        return this.amount.compareTo(other.amount) == 0;
    }
}
