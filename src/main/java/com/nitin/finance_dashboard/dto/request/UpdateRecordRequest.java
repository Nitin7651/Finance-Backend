package com.nitin.finance_dashboard.dto.request;

import com.nitin.finance_dashboard.model.RecordType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;


public record UpdateRecordRequest(
        @Positive(message = "Amount must be a positive number")
        @Digits(integer = 15, fraction = 4, message = "Amount can have at most 15 integer digits and 4 decimal places")
        BigDecimal amount,

        RecordType type,

        @Size(max = 100, message = "Category must not exceed 100 characters")
        String category,

        @PastOrPresent(message = "Date must not be in the future")
        LocalDate date,

        @Size(max = 2000, message = "Notes must not exceed 2000 characters")
        String notes
) {}

