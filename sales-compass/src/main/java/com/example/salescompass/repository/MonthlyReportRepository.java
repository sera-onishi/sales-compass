
package com.example.salescompass.repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.MonthlyReport;

public interface MonthlyReportRepository
        extends JpaRepository<MonthlyReport, Long> {

    // F08：指定した社員・対象月の月報を取得
    Optional<MonthlyReport> findByUserIdAndTargetMonth(
            Long userId,
            YearMonth targetMonth);

    // F09：社員の月報履歴を新しい順に取得
    List<MonthlyReport> findByUserIdOrderByTargetMonthDesc(
            Long userId);

    // F10：チームの指定月の月報を取得
    List<MonthlyReport> findByUserTeamIdAndTargetMonth(
            Long teamId,
            YearMonth targetMonth);
}
