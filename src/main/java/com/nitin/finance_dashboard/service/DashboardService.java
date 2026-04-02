package com.nitin.finance_dashboard.service;

import com.nitin.finance_dashboard.dto.response.CategoryTotalResponse;
import com.nitin.finance_dashboard.dto.response.SummaryResponse;
import com.nitin.finance_dashboard.dto.response.TrendResponse;
import com.nitin.finance_dashboard.repository.FinancialRecordRepository;
import com.nitin.finance_dashboard.model.RecordType;
import com.nitin.finance_dashboard.dto.response.RecordResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final FinancialRecordRepository recordRepository;

    public SummaryResponse getSummary() {
        BigDecimal totalIncome   = recordRepository.sumAmountByType(RecordType.INCOME);
        BigDecimal totalExpenses = recordRepository.sumAmountByType(RecordType.EXPENSE);
        BigDecimal netBalance    = totalIncome.subtract(totalExpenses);
        long totalRecords        = recordRepository.count();
        return new SummaryResponse(totalIncome, totalExpenses, netBalance, totalRecords);
    }

    public List<CategoryTotalResponse> getCategoryTotals() {
        return recordRepository.findCategoryTotals().stream()
                .map(row -> new CategoryTotalResponse(
                        (String) row[0],
                        toBigDecimal(row[1]),
                        toBigDecimal(row[2])))
                .collect(Collectors.toList());
    }

    public List<TrendResponse> getTrends(String period) {
        List<Object[]> rows = "weekly".equalsIgnoreCase(period)
                ? recordRepository.findWeeklyTrends()
                : recordRepository.findMonthlyTrends();

        return rows.stream()
                .map(row -> new TrendResponse(
                        row[0].toString(),
                        toBigDecimal(row[1]),
                        toBigDecimal(row[2])))
                .collect(Collectors.toList());
    }

    public List<RecordResponse> getRecentRecords(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 100);
        return recordRepository.findRecent(PageRequest.of(0, safeLimit))
                .stream()
                .map(RecordResponse::from)
                .collect(Collectors.toList());
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return BigDecimal.ZERO;
        if (value instanceof BigDecimal bd) return bd;
        return new BigDecimal(value.toString());
    }
}

