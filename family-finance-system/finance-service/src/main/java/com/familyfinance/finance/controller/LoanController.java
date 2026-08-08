package com.familyfinance.finance.controller;

import com.familyfinance.common.response.ApiResponse;
import com.familyfinance.finance.dto.LoanPaymentRequest;
import com.familyfinance.finance.dto.LoanRequest;
import com.familyfinance.finance.dto.LoanResponse;
import com.familyfinance.finance.dto.LoanSummaryResponse;
import com.familyfinance.finance.entity.LoanPayment;
import com.familyfinance.finance.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/finance/loans")
@RequiredArgsConstructor
@Tag(name = "Loan Service", description = "🔒 Loan tracking with reducing-balance interest and weekly/monthly repayments - requires Bearer JWT")
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @Operation(summary = "Take out a new loan", description = "e.g. Bike Loan, Car Loan, Home Loan - with an interest rate and weekly/monthly repayment cadence")
    public ResponseEntity<ApiResponse<LoanResponse>> create(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Loan recorded", loanService.createLoan(request), HttpStatus.CREATED.value()));
    }

    @GetMapping
    @Operation(summary = "List loans", description = "Includes computed accrued interest due and next due date for each loan")
    public ResponseEntity<ApiResponse<List<LoanResponse>>> list(@RequestParam(required = false) Long familyId) {
        return ResponseEntity.ok(ApiResponse.success(loanService.listLoans(familyId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single loan")
    public ResponseEntity<ApiResponse<LoanResponse>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(loanService.getLoan(id)));
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Record a payment", description = "Automatically splits the payment between accrued interest and principal, reducing the outstanding balance")
    public ResponseEntity<ApiResponse<LoanResponse>> pay(@PathVariable Long id, @Valid @RequestBody LoanPaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Payment recorded", loanService.recordPayment(id, request)));
    }

    @GetMapping("/{id}/payments")
    @Operation(summary = "List a loan's payment history")
    public ResponseEntity<ApiResponse<List<LoanPayment>>> payments(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(loanService.listPayments(id)));
    }

    @GetMapping("/summary")
    @Operation(summary = "Get total borrowed, outstanding and interest paid across all loans")
    public ResponseEntity<ApiResponse<LoanSummaryResponse>> summary(@RequestParam(required = false) Long familyId) {
        return ResponseEntity.ok(ApiResponse.success(loanService.summary(familyId)));
    }
}
