package com.bank.loan.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class LoanRequestDto {

    @NotNull
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    private BigDecimal amount;

    @NotNull
    @Min(value = 1, message = "El plazo debe ser al menos 1 mes")
    @Max(value = 360, message = "El plazo no puede exceder 360 meses")
    private Integer termMonths;

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Integer getTermMonths() { return termMonths; }
    public void setTermMonths(Integer termMonths) { this.termMonths = termMonths; }
}
