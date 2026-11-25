
package com.example.salescompass.service;

import java.time.YearMonth;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.salescompass.entity.MonthlyReport;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.MonthlyReportRepository;
import com.example.salescompass.repository.UserRepository;

@Service
public class MonthlyReportService {

    private final MonthlyReportRepository monthlyReportRepository;
    private final UserRepository userRepository;

    public MonthlyReportService(
            MonthlyReportRepository monthlyReportRepository,
            UserRepository userRepository) {

        this.monthlyReportRepository = monthlyReportRepository;
        this.userRepository = userRepository;
    }

    // F08：自分の月報を取得
    public MonthlyReport findMyReport(
            String email, YearMonth month) {

        User user = findLoginUser(email);

        checkUserRole(user);

        return monthlyReportRepository
                .findByUserIdAndTargetMonth(user.getId(), month)
                .orElseGet(() -> {
                    MonthlyReport report = new MonthlyReport();
                    report.setTargetMonth(month);
                    return report;
                });
    }

    // F08：月報を新規作成または更新
    @Transactional
    public void saveMyReport(
            String email,
            YearMonth month,
            String goodPoints,
            String challenges,
            String nextMonthGoals) {

        User user = findLoginUser(email);

        checkUserRole(user);

        MonthlyReport report = monthlyReportRepository
                .findByUserIdAndTargetMonth(user.getId(), month)
                .orElseGet(() -> {
                    MonthlyReport newReport = new MonthlyReport();
                    newReport.setUser(user);
                    newReport.setTargetMonth(month);
                    return newReport;
                });

        report.setGoodPoints(goodPoints);
        report.setChallenges(challenges);
        report.setNextMonthGoals(nextMonthGoals);

        monthlyReportRepository.save(report);
    }

    // F09：自分の過去の月報を一覧取得
    @Transactional(readOnly = true)
    public List<MonthlyReport> findMyReportHistory(String email) {

        User user = findLoginUser(email);

        checkUserRole(user);

        return monthlyReportRepository
                .findByUserIdOrderByTargetMonthDesc(user.getId());
    }

    // ログインユーザーを取得
    private User findLoginUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(
                        "ユーザーが見つかりません"));
    }

    // 一般社員だけが月報を操作できる
    private void checkUserRole(User user) {

        if (!"USER".equals(user.getRole())) {
            throw new AccessDeniedException(
                    "月報の操作権限がありません");
        }
    }
}
