package com.poc.csrf.domain;

import java.time.Instant;
import java.util.UUID;

public sealed interface Transaction permits Transaction.Payment, Transaction.Refund {
    
    UUID id();
    Instant timestamp();
    Amount amount();
    
    record Payment(
        UUID id,
        Instant timestamp,
        Amount amount,
        String recipient
    ) implements Transaction {
        public Payment {
            if (amount.value() <= 0) {
                throw new IllegalArgumentException("Payment amount must be positive");
            }
        }
    }
    
    record Refund(
        UUID id,
        Instant timestamp,
        Amount amount,
        UUID originalTransactionId
    ) implements Transaction {
        public Refund {
            if (amount.value() <= 0) {
                throw new IllegalArgumentException("Refund amount must be positive");
            }
        }
    }
}
