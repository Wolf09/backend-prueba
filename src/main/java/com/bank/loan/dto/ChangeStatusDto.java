package com.bank.loan.dto;

import com.bank.loan.entity.LoanStatus;
import jakarta.validation.constraints.NotNull;

public class ChangeStatusDto {

    @NotNull
    private LoanStatus status;

    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
}
