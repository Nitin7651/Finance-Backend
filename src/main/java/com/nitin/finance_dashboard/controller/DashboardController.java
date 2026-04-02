package com.nitin.finance_dashboard.controller;

import com.nitin.finance_dashboard.service.DashboardService;
import com.nitin.finance_dashboard.dto.response.CategoryTotalResponse;
import com.nitin.finance_dashboard.dto.response.SummaryResponse;
import com.nitin.finance_dashboard.dto.response.TrendResponse;
import com.nitin.finance_dashboard.dto.response.RecordResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Aggregated analytics endpoints for the finance dashboard.")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get financial summary (income, expenses, net balance, record count)",
               description = "ALL roles")
    public ResponseEntity<SummaryResponse> getSummary() {
        return ResponseEntity.ok(dashboardService.getSummary());
    }

    @GetMapping("/categories")
    @Operation(summary = "Get per-category income and expense totals",
               description = "ADMIN and ANALYST")
    public ResponseEntity<List<CategoryTotalResponse>> getCategoryTotals() {
        return ResponseEntity.ok(dashboardService.getCategoryTotals());
    }

    @GetMapping("/trends")
    @Operation(summary = "Get income/expense trends over time",
               description = "ADMIN and ANALYST. Use ?period=monthly (default) or ?period=weekly")
    public ResponseEntity<List<TrendResponse>> getTrends(
            @RequestParam(defaultValue = "monthly") String period) {
        return ResponseEntity.ok(dashboardService.getTrends(period));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get most recent financial records",
               description = "ALL roles. Use ?limit=N (default 10, max 100)")
    public ResponseEntity<List<RecordResponse>> getRecentRecords(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(dashboardService.getRecentRecords(limit));
    }
}


