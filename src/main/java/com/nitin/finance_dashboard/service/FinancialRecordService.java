package com.nitin.finance_dashboard.service;

import com.nitin.finance_dashboard.model.FinancialRecord;
import com.nitin.finance_dashboard.model.RecordType;
import com.nitin.finance_dashboard.repository.FinancialRecordRepository;
import com.nitin.finance_dashboard.exception.ResourceNotFoundException;
import com.nitin.finance_dashboard.dto.request.*;
import com.nitin.finance_dashboard.dto.response.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FinancialRecordService {

    private final FinancialRecordRepository recordRepository;

    @Transactional
    public RecordResponse createRecord(CreateRecordRequest request) {
        FinancialRecord record = FinancialRecord.builder()
                .amount(request.amount())
                .type(request.type())
                .category(request.category())
                .date(request.date())
                .notes(request.notes())
                .build();
        FinancialRecord saved = recordRepository.save(record);
        log.info("Created record: {} | {} | {}", saved.getId(), saved.getType(), saved.getAmount());
        return RecordResponse.from(saved);
    }

    public PagedResponse<RecordResponse> getRecords(RecordType type, String category,
                                           LocalDate from, LocalDate to, int page, int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "date", "createdAt"));
        Page<RecordResponse> pagedResult = recordRepository.findWithFilters(type, category, from, to, pageable)
                .map(RecordResponse::from);
        return PagedResponse.from(pagedResult);
    }

    public RecordResponse getRecordById(UUID id) {
        return recordRepository.findById(id)
                .map(RecordResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", id));
    }

    @Transactional
    public RecordResponse updateRecord(UUID id, UpdateRecordRequest request) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", id));
        java.util.Optional.ofNullable(request.amount()).ifPresent(record::setAmount);
        java.util.Optional.ofNullable(request.type()).ifPresent(record::setType);
        java.util.Optional.ofNullable(request.category()).ifPresent(record::setCategory);
        java.util.Optional.ofNullable(request.date()).ifPresent(record::setDate);
        java.util.Optional.ofNullable(request.notes()).ifPresent(record::setNotes);
        log.info("Updated record: {}", id);
        return RecordResponse.from(recordRepository.save(record));
    }

    @Transactional
    public void deleteRecord(UUID id) {
        FinancialRecord record = recordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Financial record", id));
        record.setDeleted(true);
        recordRepository.save(record);
        log.info("Soft deleted record: {}", id);
    }
}




