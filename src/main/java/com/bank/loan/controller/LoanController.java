package com.bank.loan.controller;

import com.bank.loan.dto.LoanRequestDto;
import com.bank.loan.dto.LoanResponseDto;
import com.bank.loan.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "http://localhost:4200")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponseDto> requestLoan(
            @Valid @RequestBody LoanRequestDto dto,
            Authentication authentication) {

        String username = authentication.getName();
        LoanResponseDto response = loanService.requestLoan(username, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<List<LoanResponseDto>> getMyLoans(Authentication authentication) {
        return ResponseEntity.ok(loanService.getMyLoans(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoanResponseDto> getLoanStatus(
            @PathVariable Long id,
            Authentication authentication) {

        return ResponseEntity.ok(loanService.getLoanStatus(id, authentication.getName()));
    }
}
