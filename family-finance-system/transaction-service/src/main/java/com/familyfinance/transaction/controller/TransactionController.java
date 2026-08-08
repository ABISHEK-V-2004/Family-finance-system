package com.familyfinance.transaction.controller;

import com.familyfinance.common.dto.TransactionEvent;
import com.familyfinance.common.response.ApiResponse;
import com.familyfinance.transaction.dto.TransactionRequest;
import com.familyfinance.transaction.entity.Transaction;
import com.familyfinance.transaction.entity.TransactionType;
import com.familyfinance.transaction.repository.TransactionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transaction")
@RequiredArgsConstructor
@Tag(name = "Transaction Service", description = "🔒 Income and Expense management APIs - requires Bearer JWT")
public class TransactionController {

    private static final String TOPIC = "transaction-events";

    private final TransactionRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping("/income")
    @Operation(summary = "Record income")
    public ResponseEntity<ApiResponse<Transaction>> createIncome(@Valid @RequestBody TransactionRequest request) {
        Transaction saved = save(request, TransactionType.INCOME);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Income recorded", saved, HttpStatus.CREATED.value()));
    }

    @PostMapping("/expense")
    @Operation(summary = "Record expense")
    public ResponseEntity<ApiResponse<Transaction>> createExpense(@Valid @RequestBody TransactionRequest request) {
        Transaction saved = save(request, TransactionType.EXPENSE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense recorded", saved, HttpStatus.CREATED.value()));
    }

    @GetMapping("/income")
    @Operation(summary = "List all income entries")
    public ResponseEntity<ApiResponse<List<Transaction>>> getIncome() {
        return ResponseEntity.ok(ApiResponse.success(repository.findByType(TransactionType.INCOME)));
    }

    @GetMapping("/expense")
    @Operation(summary = "List all expense entries")
    public ResponseEntity<ApiResponse<List<Transaction>>> getExpense() {
        return ResponseEntity.ok(ApiResponse.success(repository.findByType(TransactionType.EXPENSE)));
    }

    private Transaction save(TransactionRequest request, TransactionType type) {
        Transaction transaction = Transaction.builder()
                .type(type)
                .amount(request.getAmount())
                .category(request.getCategory())
                .description(request.getDescription())
                .familyId(request.getFamilyId())
                .familyMemberId(request.getFamilyMemberId())
                .familyMemberName(request.getFamilyMemberName())
                .build();
        transaction = repository.save(transaction);

        // Notify report-service asynchronously via Kafka
        kafkaTemplate.send(TOPIC, new TransactionEvent(
                transaction.getId(), transaction.getFamilyId(), type.name(),
                transaction.getAmount(), transaction.getCategory()));

        return transaction;
    }
}
