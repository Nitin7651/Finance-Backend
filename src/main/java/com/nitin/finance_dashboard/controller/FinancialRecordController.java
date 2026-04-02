package com.nitin.finance_dashboard.controller;

import com.nitin.finance_dashboard.model.RecordType;
import com.nitin.finance_dashboard.service.FinancialRecordService;
import com.nitin.finance_dashboard.dto.request.*;
import com.nitin.finance_dashboard.dto.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/records")
@RequiredArgsConstructor
@Tag(name = "Financial Records", description = "CRUD and filtering for financial records (transactions).")
public class FinancialRecordController {

    private final FinancialRecordService recordService;

    @PostMapping
    @Operation(summary = "Create a financial record", description = "ADMIN only")
    public ResponseEntity<RecordResponse> createRecord(@Valid @RequestBody CreateRecordRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(recordService.createRecord(request));
    }

    @GetMapping
    @Operation(summary = "List records with optional filters",
               description = "ALL roles. Supports filtering by type, category, date range and pagination.")
    public ResponseEntity<PagedResponse<RecordResponse>> getRecords(
            @RequestParam(required = false) RecordType type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(recordService.getRecords(type, category, from, to, page, size));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a single record by ID", description = "ALL roles")
    public ResponseEntity<RecordResponse> getRecordById(@PathVariable UUID id) {
        return ResponseEntity.ok(recordService.getRecordById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a financial record (partial update supported)", description = "ADMIN only")
    public ResponseEntity<RecordResponse> updateRecord(@PathVariable UUID id,
                                                       @Valid @RequestBody UpdateRecordRequest request) {
        return ResponseEntity.ok(recordService.updateRecord(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a financial record", description = "ADMIN only")
    public ResponseEntity<Void> deleteRecord(@PathVariable UUID id) {
        recordService.deleteRecord(id);
        return ResponseEntity.noContent().build();
    }
}



