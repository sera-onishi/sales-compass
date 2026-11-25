
package com.example.salescompass.repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.MonthlyReport;

public interface MonthlyReportRepository
        extends JpaRepository<MonthlyReport, Long> {

    // 指定したユーザー・年月の月報を取得
    Optional<MonthlyReport> findByUserIdAndTargetMonth(
            Long userId,
            YearMonth targetMonth);

    // 指定したユーザーの月報を新しい月から順番に取得
    List<MonthlyReport> findByUserIdOrderByTargetMonthDesc(
            Long userId);
}
