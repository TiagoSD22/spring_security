package com.poc.csrf.service;

import com.poc.csrf.domain.Amount;
import com.poc.csrf.domain.Transaction;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TransactionService {
    
    private final Map<UUID, Transaction> transactions = new ConcurrentHashMap<>();
    
    public Transaction.Payment createPayment(Amount amount, String recipient) {
        var payment = new Transaction.Payment(
            UUID.randomUUID(),
            Instant.now(),
            amount,
            recipient
        );
        transactions.put(payment.id(), payment);
        return payment;
    }
    
    public Transaction.Refund createRefund(UUID originalTransactionId, Amount amount) {
        return transactions.get(originalTransactionId) switch {
            case Transaction.Payment payment when payment.amount().value()
                    .compareTo(amount.value()) >= 0 -> {
                var refund = new Transaction.Refund(
                    UUID.randomUUID(),
                    Instant.now(),
                    amount,
                    originalTransactionId
                );
                transactions.put(refund.id(), refund);
                yield refund;
            }
            case null -> throw new IllegalArgumentException(
                "Original transaction not found: " + originalTransactionId
            );
            default -> throw new IllegalArgumentException(
                "Refund amount exceeds original payment"
            );
        };
    }
    
    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions.values());
    }
    
    public Optional<Transaction> getTransaction(UUID id) {
        return Optional.ofNullable(transactions.get(id));
    }
}
