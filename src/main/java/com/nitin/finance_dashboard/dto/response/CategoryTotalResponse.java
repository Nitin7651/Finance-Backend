package com.nitin.finance_dashboard.dto.response;

import java.math.BigDecimal;

public record CategoryTotalResponse(
        String category,
        BigDecimal totalIncome,
        BigDecimal totalExpenses
) {}

