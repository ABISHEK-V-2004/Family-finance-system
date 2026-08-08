package com.familyfinance.finance.service;

import com.familyfinance.common.exception.BadRequestException;
import com.familyfinance.common.exception.ResourceNotFoundException;
import com.familyfinance.finance.dto.*;
import com.familyfinance.finance.entity.Loan;
import com.familyfinance.finance.entity.LoanPayment;
import com.familyfinance.finance.entity.RepaymentFrequency;
import com.familyfinance.finance.repository.LoanPaymentRepository;
import com.familyfinance.finance.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * EMI-style loans: at creation you fix a tenure (in months) and a
 * repayment frequency (weekly/monthly), and the app computes a FIXED
 * periodic installment amount up front - exactly like a bank loan - using
 * the standard amortization formula:
 *
 *   installment = P * r * (1+r)^n / ((1+r)^n - 1)
 *
 * where P = principal, r = the interest rate FOR ONE PERIOD (derived from
 * the annual rate), and n = total number of installments over the tenure.
 *
 * Each payment's interest portion is calculated from the SCHEDULE
 * (outstanding balance x period rate), not from how many real calendar
 * days have passed - so interest is correctly non-zero from the very
 * first payment, and the loan amortizes to exactly zero after the
 * planned number of installments if you pay the installment amount each
 * time (early/extra payments just close it out sooner).
 */
@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final LoanPaymentRepository paymentRepository;

    public LoanResponse createLoan(LoanRequest request) {
        RepaymentFrequency frequency = parseFrequency(request.getRepaymentFrequency());
        LocalDate startDate = request.getStartDate() != null ? request.getStartDate() : LocalDate.now();

        int totalInstallments = totalInstallments(request.getTenureMonths(), frequency);
        BigDecimal periodRate = periodRate(request.getInterestRatePercent(), frequency);
        BigDecimal installmentAmount = calculateInstallment(request.getPrincipalAmount(), periodRate, totalInstallments);

        Loan loan = Loan.builder()
                .loanType(request.getLoanType())
                .description(request.getDescription())
                .principalAmount(request.getPrincipalAmount())
                .interestRatePercent(request.getInterestRatePercent())
                .repaymentFrequency(frequency)
                .outstandingPrincipal(request.getPrincipalAmount())
                .tenureMonths(request.getTenureMonths())
                .totalInstallments(totalInstallments)
                .installmentAmount(installmentAmount)
                .installmentsPaid(0)
                .totalInterestPaid(BigDecimal.ZERO)
                .status("ACTIVE")
                .startDate(startDate)
                .lastAccrualDate(startDate)
                .familyId(request.getFamilyId())
                .familyMemberId(request.getFamilyMemberId())
                .familyMemberName(request.getFamilyMemberName())
                .build();

        loan = loanRepository.save(loan);
        return toResponse(loan);
    }

    public List<LoanResponse> listLoans(Long familyId) {
        List<Loan> loans = familyId != null ? loanRepository.findByFamilyId(familyId) : loanRepository.findAll();
        return loans.stream().map(this::toResponse).toList();
    }

    public LoanResponse getLoan(Long id) {
        return toResponse(findLoan(id));
    }

    public List<LoanPayment> listPayments(Long loanId) {
        findLoan(loanId);
        return paymentRepository.findByLoanIdOrderByPaidAtDesc(loanId);
    }

    @Transactional
    public LoanResponse recordPayment(Long loanId, LoanPaymentRequest request) {
        Loan loan = findLoan(loanId);

        if ("CLOSED".equals(loan.getStatus())) {
            throw new BadRequestException("This loan is already closed - nothing left to pay.");
        }

        BigDecimal periodRate = periodRate(loan.getInterestRatePercent(), loan.getRepaymentFrequency());
        BigDecimal interestDue = loan.getOutstandingPrincipal()
                .multiply(periodRate)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal paymentAmount = request.getAmount();
        BigDecimal interestPortion = paymentAmount.min(interestDue);
        BigDecimal principalPortion = paymentAmount.subtract(interestPortion);

        // Don't let a payment reduce principal below zero - cap it, so a
        // final larger-than-needed payment just closes the loan cleanly
        // instead of leaving a negative balance.
        if (principalPortion.compareTo(loan.getOutstandingPrincipal()) > 0) {
            principalPortion = loan.getOutstandingPrincipal();
            paymentAmount = interestPortion.add(principalPortion);
        }

        loan.setOutstandingPrincipal(loan.getOutstandingPrincipal().subtract(principalPortion));
        loan.setTotalInterestPaid(loan.getTotalInterestPaid().add(interestPortion));
        loan.setInstallmentsPaid(loan.getInstallmentsPaid() + 1);
        loan.setLastAccrualDate(LocalDate.now());

        if (loan.getOutstandingPrincipal().compareTo(BigDecimal.valueOf(0.01)) <= 0) {
            loan.setOutstandingPrincipal(BigDecimal.ZERO);
            loan.setStatus("CLOSED");
        }

        loan = loanRepository.save(loan);

        LoanPayment payment = LoanPayment.builder()
                .loanId(loan.getId())
                .amount(paymentAmount)
                .principalPortion(principalPortion)
                .interestPortion(interestPortion)
                .outstandingAfter(loan.getOutstandingPrincipal())
                .build();
        paymentRepository.save(payment);

        return toResponse(loan);
    }

    public LoanSummaryResponse summary(Long familyId) {
        List<Loan> loans = familyId != null ? loanRepository.findByFamilyId(familyId) : loanRepository.findAll();

        BigDecimal totalPrincipal = sum(loans, Loan::getPrincipalAmount);
        BigDecimal totalOutstanding = sum(loans, Loan::getOutstandingPrincipal);
        BigDecimal totalInterestPaid = sum(loans, Loan::getTotalInterestPaid);
        long active = loans.stream().filter(l -> "ACTIVE".equals(l.getStatus())).count();
        long closed = loans.stream().filter(l -> "CLOSED".equals(l.getStatus())).count();

        return LoanSummaryResponse.builder()
                .totalPrincipalBorrowed(totalPrincipal)
                .totalOutstanding(totalOutstanding)
                .totalInterestPaid(totalInterestPaid)
                .activeLoanCount((int) active)
                .closedLoanCount((int) closed)
                .build();
    }

    // ---------- amortization math ----------

    /** Number of installments over the tenure, for the given frequency. */
    private int totalInstallments(int tenureMonths, RepaymentFrequency frequency) {
        if (frequency == RepaymentFrequency.MONTHLY) {
            return tenureMonths;
        }
        // weeks in the tenure, using the standard 52 weeks/year convention
        return (int) Math.round(tenureMonths * (52.0 / 12.0));
    }

    /** Annual rate converted to a per-period rate for the given frequency. */
    private BigDecimal periodRate(BigDecimal annualRatePercent, RepaymentFrequency frequency) {
        int periodsPerYear = frequency == RepaymentFrequency.MONTHLY ? 12 : 52;
        return annualRatePercent
                .divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(periodsPerYear), 10, RoundingMode.HALF_UP);
    }

    /**
     * Standard reducing-balance installment formula:
     *   installment = P * r * (1+r)^n / ((1+r)^n - 1)
     * Falls back to a plain equal split (P / n) for a zero-interest loan,
     * since the formula above divides by zero when r = 0.
     */
    private BigDecimal calculateInstallment(BigDecimal principal, BigDecimal periodRate, int totalInstallments) {
        if (periodRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(totalInstallments), 2, RoundingMode.HALF_UP);
        }

        double p = principal.doubleValue();
        double r = periodRate.doubleValue();
        double n = totalInstallments;

        double compounded = Math.pow(1 + r, n);
        double installment = p * r * compounded / (compounded - 1);

        return BigDecimal.valueOf(installment).setScale(2, RoundingMode.HALF_UP);
    }

    private LocalDate nextDueDate(Loan loan) {
        return loan.getRepaymentFrequency() == RepaymentFrequency.WEEKLY
                ? loan.getLastAccrualDate().plusWeeks(1)
                : loan.getLastAccrualDate().plusMonths(1);
    }

    private LoanResponse toResponse(Loan loan) {
        if ("CLOSED".equals(loan.getStatus())) {
            return LoanResponse.from(loan, BigDecimal.ZERO, null);
        }
        BigDecimal periodRate = periodRate(loan.getInterestRatePercent(), loan.getRepaymentFrequency());
        BigDecimal interestDue = loan.getOutstandingPrincipal()
                .multiply(periodRate)
                .setScale(2, RoundingMode.HALF_UP);
        return LoanResponse.from(loan, interestDue, nextDueDate(loan));
    }

    private Loan findLoan(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found: " + id));
    }

    private RepaymentFrequency parseFrequency(String value) {
        try {
            return RepaymentFrequency.valueOf(value.trim().toUpperCase());
        } catch (Exception e) {
            throw new BadRequestException("repaymentFrequency must be WEEKLY or MONTHLY");
        }
    }

    private BigDecimal sum(List<Loan> loans, java.util.function.Function<Loan, BigDecimal> extractor) {
        return loans.stream().map(extractor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
