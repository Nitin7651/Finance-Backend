package com.nitin.finance_dashboard.repository;

import com.nitin.finance_dashboard.model.RecordType;
import com.nitin.finance_dashboard.model.FinancialRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface FinancialRecordRepository extends JpaRepository<FinancialRecord, UUID> {


    @Query("""
            SELECT r FROM FinancialRecord r
            WHERE (:type     IS NULL OR r.type = :type)
              AND (:category IS NULL OR LOWER(r.category) = LOWER(CAST(:category AS string)))
              AND (:fromDate  IS NULL OR r.date >= :fromDate)
              AND (:toDate    IS NULL OR r.date <= :toDate)
            """)
    Page<FinancialRecord> findWithFilters(
            @Param("type")     RecordType type,
            @Param("category") String category,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate")   LocalDate toDate,
            Pageable pageable);


    @Query("SELECT COALESCE(SUM(r.amount), 0) FROM FinancialRecord r WHERE r.type = :type")
    BigDecimal sumAmountByType(@Param("type") RecordType type);


    @Query("""
            SELECT r.category,
                   SUM(CASE WHEN r.type = 'INCOME'  THEN r.amount ELSE 0 END),
                   SUM(CASE WHEN r.type = 'EXPENSE' THEN r.amount ELSE 0 END)
            FROM FinancialRecord r
            GROUP BY r.category
            ORDER BY r.category
            """)
    List<Object[]> findCategoryTotals();


    @Query(value = """
            SELECT TO_CHAR(date, 'YYYY-MM') AS period,
                   SUM(CASE WHEN type = 'INCOME'  THEN amount ELSE 0 END) AS income,
                   SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) AS expense
            FROM financial_records
            WHERE date >= CURRENT_DATE - INTERVAL '12 months'
            GROUP BY TO_CHAR(date, 'YYYY-MM')
            ORDER BY period
            """, nativeQuery = true)
    List<Object[]> findMonthlyTrends();


    @Query(value = """
            SELECT TO_CHAR(date_trunc('week', date::timestamp), 'YYYY-MM-DD') AS period,
                   SUM(CASE WHEN type = 'INCOME'  THEN amount ELSE 0 END) AS income,
                   SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END) AS expense
            FROM financial_records
            WHERE date >= CURRENT_DATE - INTERVAL '12 weeks'
            GROUP BY date_trunc('week', date::timestamp)
            ORDER BY period
            """, nativeQuery = true)
    List<Object[]> findWeeklyTrends();


    @Query("SELECT r FROM FinancialRecord r ORDER BY r.date DESC, r.createdAt DESC")
    List<FinancialRecord> findRecent(Pageable pageable);
}



