package com.familyfinance.report.config;

import com.familyfinance.common.dto.FinanceEvent;
import com.familyfinance.common.dto.TransactionEvent;
import com.familyfinance.report.entity.FinanceSummary;
import com.familyfinance.report.entity.TransactionSummary;
import com.familyfinance.report.repository.FinanceSummaryRepository;
import com.familyfinance.report.repository.TransactionSummaryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TransactionEventListener {

    private final TransactionSummaryRepository repository;
    private final FinanceSummaryRepository financeSummaryRepository;

    @KafkaListener(topics = "transaction-events", groupId = "report-service-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void onTransactionEvent(TransactionEvent event) {
        TransactionSummary summary = TransactionSummary.builder()
                .transactionId(event.getTransactionId())
                .familyId(event.getFamilyId())
                .type(event.getType())
                .amount(event.getAmount())
                .category(event.getCategory())
                .build();
        repository.save(summary);
    }

    @KafkaListener(topics = "finance-events", groupId = "report-service-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void onFinanceEvent(FinanceEvent event) {
        FinanceSummary summary = FinanceSummary.builder()
                .itemId(event.getItemId())
                .familyId(event.getFamilyId())
                .type(event.getType())
                .amount(event.getAmount())
                .build();
        financeSummaryRepository.save(summary);
    }
}
