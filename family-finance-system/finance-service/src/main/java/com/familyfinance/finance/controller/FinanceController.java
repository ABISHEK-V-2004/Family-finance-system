package com.familyfinance.finance.controller;

import com.familyfinance.common.dto.FinanceEvent;
import com.familyfinance.common.response.ApiResponse;
import com.familyfinance.finance.dto.FinanceItemRequest;
import com.familyfinance.finance.dto.FinanceSummaryResponse;
import com.familyfinance.finance.entity.FinanceItem;
import com.familyfinance.finance.entity.FinanceItemType;
import com.familyfinance.finance.repository.FinanceItemRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Savings and pawn-gold entries. Loans have their own richer module -
 * see LoanController - since they need interest, repayment tracking and
 * a running balance, which a flat FinanceItem record doesn't support.
 */
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
@Tag(name = "Finance Service", description = "🔒 Savings and pawn-gold management APIs - requires Bearer JWT. See Loan Service for loans.")
public class FinanceController {

    private static final String TOPIC = "finance-events";

    private final FinanceItemRepository repository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping("/saving")
    @Operation(summary = "Create a savings record")
    public ResponseEntity<ApiResponse<FinanceItem>> createSaving(@Valid @RequestBody FinanceItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Saving recorded", save(request, FinanceItemType.SAVING), HttpStatus.CREATED.value()));
    }

    @PostMapping("/pawn-gold")
    @Operation(summary = "Create a pawned-gold record")
    public ResponseEntity<ApiResponse<FinanceItem>> createPawnGold(@Valid @RequestBody FinanceItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Pawn gold entry recorded", save(request, FinanceItemType.PAWN_GOLD), HttpStatus.CREATED.value()));
    }

    @GetMapping("/saving")
    @Operation(summary = "List all savings records")
    public ResponseEntity<ApiResponse<List<FinanceItem>>> listSavings(@RequestParam(required = false) Long familyId) {
        return ResponseEntity.ok(ApiResponse.success(listByType(familyId, FinanceItemType.SAVING)));
    }

    @GetMapping("/pawn-gold")
    @Operation(summary = "List all pawned-gold records")
    public ResponseEntity<ApiResponse<List<FinanceItem>>> listPawnGold(@RequestParam(required = false) Long familyId) {
        return ResponseEntity.ok(ApiResponse.success(listByType(familyId, FinanceItemType.PAWN_GOLD)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get total savings and pawn-gold amounts for a household")
    public ResponseEntity<ApiResponse<FinanceSummaryResponse>> summary(@RequestParam(required = false) Long familyId) {
        List<FinanceItem> savings = listByType(familyId, FinanceItemType.SAVING);
        List<FinanceItem> pawnGold = listByType(familyId, FinanceItemType.PAWN_GOLD);

        FinanceSummaryResponse summary = FinanceSummaryResponse.builder()
                .totalSaving(sum(savings))
                .totalPawnGold(sum(pawnGold))
                .savingCount(savings.size())
                .pawnGoldCount(pawnGold.size())
                .build();

        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    private List<FinanceItem> listByType(Long familyId, FinanceItemType type) {
        return familyId != null
                ? repository.findByFamilyIdAndType(familyId, type)
                : repository.findByType(type);
    }

    private BigDecimal sum(List<FinanceItem> items) {
        return items.stream().map(FinanceItem::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private FinanceItem save(FinanceItemRequest request, FinanceItemType type) {
        FinanceItem item = FinanceItem.builder()
                .type(type)
                .amount(request.getAmount())
                .description(request.getDescription())
                .familyId(request.getFamilyId())
                .familyMemberId(request.getFamilyMemberId())
                .familyMemberName(request.getFamilyMemberName())
                .status("ACTIVE")
                .build();
        item = repository.save(item);

        kafkaTemplate.send(TOPIC, new FinanceEvent(item.getId(), item.getFamilyId(), type.name(), item.getAmount()));

        return item;
    }
}
