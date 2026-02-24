package com.bank.loan.controller;

import com.bank.loan.dto.ChangeStatusDto;
import com.bank.loan.dto.LoanResponseDto;
import com.bank.loan.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/loans")
@CrossOrigin(origins = "http://localhost:4200")
public class AdminLoanController {

    private final LoanService loanService;

    public AdminLoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public ResponseEntity<List<LoanResponseDto>> getAllLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<LoanResponseDto> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeStatusDto dto) {

        return ResponseEntity.ok(loanService.changeLoanStatus(id, dto.getStatus()));
    }
}
