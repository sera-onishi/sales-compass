
package com.example.salescompass.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import com.example.salescompass.entity.MonthlyReport;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.MonthlyReportRepository;
import com.example.salescompass.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class MonthlyReportServiceTest {

    @Mock
    private MonthlyReportRepository monthlyReportRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MonthlyReportService monthlyReportService;

    private User user;
    private YearMonth month;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("sato@example.com");
        user.setRole("USER");

        month = YearMonth.of(2026, 11);
    }

    // =========================
    // F08：月報の作成・編集
    // =========================

    @Test
    void 月報を新規作成できる() {

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(monthlyReportRepository
                .findByUserIdAndTargetMonth(null, month))
                .thenReturn(Optional.empty());

        monthlyReportService.saveMyReport(
                "sato@example.com",
                month,
                "コール件数が増えた",
                "社長対話が少ない",
                "社長対話を増やす");

        verify(monthlyReportRepository).save(argThat(report ->
                report.getUser() == user
                && month.equals(report.getTargetMonth())
                && "コール件数が増えた".equals(report.getGoodPoints())
                && "社長対話が少ない".equals(report.getChallenges())
                && "社長対話を増やす".equals(report.getNextMonthGoals())
        ));
    }

    @Test
    void 既存の月報を更新できる() {

        MonthlyReport existingReport = new MonthlyReport();
        existingReport.setUser(user);
        existingReport.setTargetMonth(month);
        existingReport.setGoodPoints("変更前");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(monthlyReportRepository
                .findByUserIdAndTargetMonth(null, month))
                .thenReturn(Optional.of(existingReport));

        monthlyReportService.saveMyReport(
                "sato@example.com",
                month,
                "変更後",
                "新しい課題",
                "新しい目標");

        assertEquals("変更後", existingReport.getGoodPoints());
        assertEquals("新しい課題", existingReport.getChallenges());
        assertEquals("新しい目標", existingReport.getNextMonthGoals());

        verify(monthlyReportRepository).save(existingReport);
    }

    @Test
    void 管理者は月報を保存できない() {

        user.setRole("MANAGER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> monthlyReportService.saveMyReport(
                        "sato@example.com",
                        month,
                        "良かったこと",
                        "課題",
                        "目標")
        );

        verify(monthlyReportRepository, never()).save(any());
    }

    @Test
    void 保存済みの月報を取得できる() {

        MonthlyReport existingReport = new MonthlyReport();
        existingReport.setUser(user);
        existingReport.setTargetMonth(month);
        existingReport.setGoodPoints("保存済みの内容");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(monthlyReportRepository
                .findByUserIdAndTargetMonth(null, month))
                .thenReturn(Optional.of(existingReport));

        MonthlyReport result =
                monthlyReportService.findMyReport(
                        "sato@example.com", month);

        assertSame(existingReport, result);
        assertEquals("保存済みの内容", result.getGoodPoints());
    }

    // =========================
    // F09：過去の月報一覧
    // =========================

    // ① 自分の月報履歴を取得できる
    @Test
    void 自分の月報履歴を取得できる() {

        MonthlyReport novemberReport = new MonthlyReport();
        novemberReport.setUser(user);
        novemberReport.setTargetMonth(YearMonth.of(2026, 11));
        novemberReport.setGoodPoints("11月の振り返り");

        MonthlyReport octoberReport = new MonthlyReport();
        octoberReport.setUser(user);
        octoberReport.setTargetMonth(YearMonth.of(2026, 10));
        octoberReport.setGoodPoints("10月の振り返り");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(monthlyReportRepository
                .findByUserIdOrderByTargetMonthDesc(null))
                .thenReturn(List.of(novemberReport, octoberReport));

        List<MonthlyReport> result =
                monthlyReportService.findMyReportHistory(
                        "sato@example.com");

        assertEquals(2, result.size());

        assertEquals(
                YearMonth.of(2026, 11),
                result.get(0).getTargetMonth());

        assertEquals(
                YearMonth.of(2026, 10),
                result.get(1).getTargetMonth());

        verify(monthlyReportRepository)
                .findByUserIdOrderByTargetMonthDesc(null);
    }

    // ② 月報がない場合、空の一覧を取得する
    @Test
    void 月報がない場合は空の一覧を返す() {

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(monthlyReportRepository
                .findByUserIdOrderByTargetMonthDesc(null))
                .thenReturn(List.of());

        List<MonthlyReport> result =
                monthlyReportService.findMyReportHistory(
                        "sato@example.com");

        assertTrue(result.isEmpty());
    }

    // ③ 管理者は社員用の月報履歴を取得できない
    @Test
    void 管理者は月報履歴を取得できない() {

        user.setRole("MANAGER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> monthlyReportService.findMyReportHistory(
                        "sato@example.com")
        );

        verify(monthlyReportRepository, never())
                .findByUserIdOrderByTargetMonthDesc(any());
    }
}
