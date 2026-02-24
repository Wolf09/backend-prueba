package com.bank.loan.service;

import com.bank.loan.dto.LoanRequestDto;
import com.bank.loan.dto.LoanResponseDto;
import com.bank.loan.entity.Loan;
import com.bank.loan.entity.LoanStatus;
import com.bank.loan.entity.User;
import com.bank.loan.exception.BusinessException;
import com.bank.loan.exception.ResourceNotFoundException;
import com.bank.loan.repository.LoanRepository;
import com.bank.loan.repository.UserRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    public LoanService(LoanRepository loanRepository, UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public LoanResponseDto requestLoan(String username, LoanRequestDto dto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado"));

        Loan loan = new Loan();
        loan.setAmount(dto.getAmount());
        loan.setTermMonths(dto.getTermMonths());
        loan.setStatus(LoanStatus.PENDING);
        loan.setUser(user);

        Loan saved = loanRepository.save(loan);
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<LoanResponseDto> getMyLoans(String username) {
        return loanRepository.findByUserUsername(username)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Cacheable(value = "loanStatus", key = "#loanId + ':' + #username")
    @Transactional(readOnly = true)
    public LoanResponseDto getLoanStatus(Long loanId, String username) {
        Loan loan = loanRepository.findByIdAndUserUsername(loanId, username)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado"));
        return toDto(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponseDto> getAllLoans() {
        return loanRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    @CacheEvict(value = "loanStatus", allEntries = true)
    public LoanResponseDto changeLoanStatus(Long loanId, LoanStatus newStatus) {
        if (newStatus == LoanStatus.PENDING) {
            throw new BusinessException("No se puede cambiar a PENDING");
        }

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Préstamo no encontrado"));

        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new BusinessException("El préstamo ya fue procesado");
        }

        loan.setStatus(newStatus);
        Loan updated = loanRepository.save(loan);

        return toDto(updated);
    }

    private LoanResponseDto toDto(Loan loan) {
        LoanResponseDto dto = new LoanResponseDto();
        dto.setId(loan.getId());
        dto.setAmount(loan.getAmount());
        dto.setTermMonths(loan.getTermMonths());
        dto.setStatus(loan.getStatus());
        dto.setUsername(loan.getUser().getUsername());
        dto.setCreatedAt(loan.getCreatedAt());
        return dto;
    }
}
