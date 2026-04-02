package com.nitin.finance_dashboard.dto.request;

import com.nitin.finance_dashboard.model.RecordType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateRecordRequest(
        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be a positive number")
        @Digits(integer = 15, fraction = 4, message = "Amount can have at most 15 integer digits and 4 decimal places")
        BigDecimal amount,

        @NotNull(message = "Type is required: INCOME or EXPENSE")
        RecordType type,

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        @NotNull(message = "Date is required")
        @PastOrPresent(message = "Date must not be in the future")
        LocalDate date,

        @Size(max = 2000, message = "Notes must not exceed 2000 characters")
        String notes
) {}

