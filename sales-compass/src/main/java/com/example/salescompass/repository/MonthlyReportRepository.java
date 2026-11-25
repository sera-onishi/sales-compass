
package com.example.salescompass.repository;

import java.time.YearMonth;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.MonthlyReport;

public interface MonthlyReportRepository
        extends JpaRepository<MonthlyReport, Long> {

    Optional<MonthlyReport> findByUserIdAndTargetMonth(
            Long userId,
            YearMonth targetMonth);
}
