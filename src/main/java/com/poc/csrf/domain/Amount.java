package com.poc.csrf.domain;

import java.math.BigDecimal;

public record Amount(BigDecimal value, Currency currency) {
    
    public Amount {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        if (currency == null) {
            throw new IllegalArgumentException("Currency cannot be null");
        }
    }
    
    public enum Currency {
        USD, EUR, GBP, JPY
    }
}
