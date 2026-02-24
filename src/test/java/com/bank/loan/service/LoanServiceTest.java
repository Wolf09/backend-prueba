package com.bank.loan.service;

import com.bank.loan.dto.LoanRequestDto;
import com.bank.loan.dto.LoanResponseDto;
import com.bank.loan.entity.Loan;
import com.bank.loan.entity.LoanStatus;
import com.bank.loan.entity.User;
import com.bank.loan.exception.BusinessException;
import com.bank.loan.repository.LoanRepository;
import com.bank.loan.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    void shouldCreateLoanWithPendingStatus() {
        User user = new User();
        user.setId(1L);
        user.setUsername("user");

        LoanRequestDto dto = new LoanRequestDto();
        dto.setAmount(new BigDecimal("1000.00"));
        dto.setTermMonths(12);

        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> {
            Loan loan = inv.getArgument(0);
            loan.setId(10L);
            return loan;
        });

        LoanResponseDto result = loanService.requestLoan("user", dto);

        assertNotNull(result);
        assertEquals(LoanStatus.PENDING, result.getStatus());
        assertEquals(new BigDecimal("1000.00"), result.getAmount());
    }

    @Test
    void shouldApprovePendingLoan() {
        User user = new User();
        user.setUsername("user");

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setUser(user);
        loan.setAmount(new BigDecimal("500.00"));
        loan.setTermMonths(6);
        loan.setStatus(LoanStatus.PENDING);

        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
        when(loanRepository.save(any(Loan.class))).thenAnswer(inv -> inv.getArgument(0));

        LoanResponseDto result = loanService.changeLoanStatus(1L, LoanStatus.APPROVED);

        assertEquals(LoanStatus.APPROVED, result.getStatus());
    }

    @Test
    void shouldFailWhenLoanAlreadyProcessed() {
        User user = new User();
        user.setUsername("user");

        Loan loan = new Loan();
        loan.setId(1L);
        loan.setUser(user);
        loan.setStatus(LoanStatus.REJECTED);

        when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));

        assertThrows(BusinessException.class,
                () -> loanService.changeLoanStatus(1L, LoanStatus.APPROVED));
    }
}
