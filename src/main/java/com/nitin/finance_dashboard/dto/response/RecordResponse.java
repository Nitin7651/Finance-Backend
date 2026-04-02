package com.nitin.finance_dashboard.dto.response;

import com.nitin.finance_dashboard.model.FinancialRecord;
import com.nitin.finance_dashboard.model.RecordType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record RecordResponse(
        UUID id,
        BigDecimal amount,
        RecordType type,
        String category,
        LocalDate date,
        String notes,
        UUID createdById,
        String createdByName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static RecordResponse from(FinancialRecord r) {
        return new RecordResponse(
                r.getId(),
                r.getAmount(),
                r.getType(),
                r.getCategory(),
                r.getDate(),
                r.getNotes(),
                r.getCreatedBy() != null ? r.getCreatedBy().getId()   : null,
                r.getCreatedBy() != null ? r.getCreatedBy().getName() : null,
                r.getCreatedAt(),
                r.getUpdatedAt());
    }
}

