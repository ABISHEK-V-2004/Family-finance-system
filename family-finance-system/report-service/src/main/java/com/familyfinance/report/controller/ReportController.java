package com.familyfinance.report.controller;

import com.familyfinance.common.response.ApiResponse;
import com.familyfinance.report.entity.FinanceSummary;
import com.familyfinance.report.entity.TransactionSummary;
import com.familyfinance.report.repository.FinanceSummaryRepository;
import com.familyfinance.report.repository.TransactionSummaryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
@Tag(name = "Report Service", description = "🔒 Dashboard and monthly reporting APIs - requires Bearer JWT")
public class ReportController {

    private final TransactionSummaryRepository repository;
    private final FinanceSummaryRepository financeSummaryRepository;

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard overview", description = "Aggregated income/expense/loan/savings/pawn-gold totals, built from Kafka-consumed events")
    public ApiResponse<Map<String, Object>> dashboard(@RequestParam(required = false) Long familyId) {
        List<TransactionSummary> summaries = familyId != null
                ? repository.findByFamilyId(familyId)
                : repository.findAll();
        List<FinanceSummary> financeSummaries = familyId != null
                ? financeSummaryRepository.findByFamilyId(familyId)
                : financeSummaryRepository.findAll();

        BigDecimal totalIncome = sumByType(summaries, "INCOME");
        BigDecimal totalExpense = sumByType(summaries, "EXPENSE");
        BigDecimal totalSaving = sumFinanceByType(financeSummaries, "SAVING");
        BigDecimal totalPawnGold = sumFinanceByType(financeSummaries, "PAWN_GOLD");

        // NOTE: loan totals are intentionally NOT included here. Loans have
        // their own module in finance-service (LoanController) with a
        // running outstanding balance that changes on every payment - the
        // frontend fetches that directly from finance-service rather than
        // through this Kafka-derived read-model, so "how much do I still
        // owe" is always exactly current rather than a moment behind.
        Map<String, Object> dashboard = Map.ofEntries(
                Map.entry("totalIncome", totalIncome),
                Map.entry("totalExpense", totalExpense),
                Map.entry("netBalance", totalIncome.subtract(totalExpense)),
                Map.entry("transactionCount", summaries.size()),
                Map.entry("totalSaving", totalSaving),
                Map.entry("totalPawnGold", totalPawnGold),
                // Excludes loans on purpose - see note above. The frontend
                // combines this with the live loan balance for the figure
                // it actually displays as "net worth".
                Map.entry("netBalanceWithSavings", totalIncome.subtract(totalExpense).add(totalSaving))
        );
        return ApiResponse.success(dashboard);
    }

    @GetMapping("/monthly-report")
    @Operation(summary = "Get monthly report", description = "Income/expense breakdown for the current calendar month")
    public ApiResponse<Map<String, Object>> monthlyReport(@RequestParam(required = false) Long familyId) {
        YearMonth currentMonth = YearMonth.from(LocalDateTime.now());

        List<TransactionSummary> summaries = (familyId != null ? repository.findByFamilyId(familyId) : repository.findAll())
                .stream()
                .filter(s -> YearMonth.from(s.getRecordedAt()).equals(currentMonth))
                .toList();

        BigDecimal totalIncome = sumByType(summaries, "INCOME");
        BigDecimal totalExpense = sumByType(summaries, "EXPENSE");

        Map<String, Object> report = Map.of(
                "month", currentMonth.toString(),
                "totalIncome", totalIncome,
                "totalExpense", totalExpense,
                "netBalance", totalIncome.subtract(totalExpense),
                "entries", summaries
        );
        return ApiResponse.success(report);
    }

    private BigDecimal sumByType(List<TransactionSummary> summaries, String type) {
        return summaries.stream()
                .filter(s -> type.equals(s.getType()))
                .map(TransactionSummary::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumFinanceByType(List<FinanceSummary> summaries, String type) {
        return summaries.stream()
                .filter(s -> type.equals(s.getType()))
                .map(FinanceSummary::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
