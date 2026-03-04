package com.poc.csrf.controller;

import com.poc.csrf.domain.Amount;
import com.poc.csrf.domain.Transaction;
import com.poc.csrf.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    
    private final TransactionService transactionService;
    
    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }
    
    @PostMapping("/payment")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TransactionResponse> createPayment(
            @RequestBody PaymentRequest request) {
        var amount = new Amount(
            request.amount(),
            Amount.Currency.valueOf(request.currency())
        );
        var payment = transactionService.createPayment(amount, request.recipient());
        return ResponseEntity.ok(TransactionResponse.from(payment));
    }
    
    @PostMapping("/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TransactionResponse> createRefund(
            @RequestBody RefundRequest request) {
        var amount = new Amount(
            request.amount(),
            Amount.Currency.valueOf(request.currency())
        );
        var refund = transactionService.createRefund(
            request.originalTransactionId(),
            amount
        );
        return ResponseEntity.ok(TransactionResponse.from(refund));
    }
    
    @GetMapping
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        var transactions = transactionService.getAllTransactions()
            .stream()
            .map(TransactionResponse::from)
            .toList();
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransaction(@PathVariable UUID id) {
        return transactionService.getTransaction(id)
            .map(TransactionResponse::from)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    record PaymentRequest(BigDecimal amount, String currency, String recipient) {}
    record RefundRequest(UUID originalTransactionId, BigDecimal amount, String currency) {}
    
    record TransactionResponse(
        UUID id,
        String timestamp,
        BigDecimal amount,
        String currency,
        String type,
        String details
    ) {
        static TransactionResponse from(Transaction transaction) {
            return switch (transaction) {
                case Transaction.Payment p -> new TransactionResponse(
                    p.id(),
                    p.timestamp().toString(),
                    p.amount().value(),
                    p.amount().currency().name(),
                    "PAYMENT",
                    "Recipient: " + p.recipient()
                );
                case Transaction.Refund r -> new TransactionResponse(
                    r.id(),
                    r.timestamp().toString(),
                    r.amount().value(),
                    r.amount().currency().name(),
                    "REFUND",
                    "Original: " + r.originalTransactionId()
                );
            };
        }
    }
}
