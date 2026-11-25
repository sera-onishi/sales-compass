
package com.example.salescompass.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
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
import com.example.salescompass.entity.Team;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.MonthlyReportRepository;
import com.example.salescompass.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class MonthlyReportManagerTest {

    @Mock
    private MonthlyReportRepository monthlyReportRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private MonthlySummaryService monthlySummaryService;

    @InjectMocks
    private MonthlyReportService monthlyReportService;

    private User manager;
    private User member;
    private Team team;
    private YearMonth month;

    @BeforeEach
    void setUp() throws Exception {

        month = YearMonth.of(2026, 11);

        team = new Team();
        setId(team, 10L);

        manager = new User();
        setId(manager, 1L);
        manager.setEmail("tanaka@example.com");
        manager.setRole("MANAGER");
        manager.setTeam(team);

        member = new User();
        setId(member, 2L);
        member.setEmail("sato@example.com");
        member.setName("佐藤");
        member.setRole("USER");
        member.setTeam(team);
    }

    // ① 管理者が月報と営業実績を取得できる
    @Test
    void 管理者がチーム月報と実績を取得できる() {

        MonthlyReport report = new MonthlyReport();
        report.setUser(member);
        report.setTargetMonth(month);
        report.setGoodPoints("架電数が増えた");
        report.setChallenges("社長対話が少ない");
        report.setNextMonthGoals("社長対話を増やす");

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        when(userRepository.findByTeamId(10L))
                .thenReturn(List.of(member));

        when(monthlyReportRepository
                .findByUserTeamIdAndTargetMonth(10L, month))
                .thenReturn(List.of(report));

        var memberSummary =
                new MonthlySummaryService.MemberSummary(
                        2L, "佐藤", 100, 20, 5);

        var summary =
                new MonthlySummaryService.MonthlySummary(
                        month,
                        true,
                        "営業チーム",
                        100,
                        20,
                        5,
                        List.of(memberSummary));

        when(monthlySummaryService.getMonthlySummary(
                "tanaka@example.com", month))
                .thenReturn(summary);

        var result = monthlyReportService
                .getManagerMonthlyReports(
                        "tanaka@example.com", month);

        assertEquals(1, result.members().size());

        var actual = result.members().get(0);

        assertEquals("佐藤", actual.userName());
        assertTrue(actual.submitted());
        assertEquals("架電数が増えた", actual.goodPoints());
        assertEquals("社長対話が少ない", actual.challenges());
        assertEquals("社長対話を増やす", actual.nextMonthGoals());
        assertEquals(100, actual.totalCalls());
        assertEquals(20, actual.totalTalks());
        assertEquals(5, actual.totalAppointments());
    }

    // ② 未提出の社員も一覧に表示される
    @Test
    void 月報未提出の社員も表示される() {

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        when(userRepository.findByTeamId(10L))
                .thenReturn(List.of(member));

        when(monthlyReportRepository
                .findByUserTeamIdAndTargetMonth(10L, month))
                .thenReturn(List.of());

        var summary =
                new MonthlySummaryService.MonthlySummary(
                        month,
                        true,
                        "営業チーム",
                        0,
                        0,
                        0,
                        List.of());

        when(monthlySummaryService.getMonthlySummary(
                "tanaka@example.com", month))
                .thenReturn(summary);

        var result = monthlyReportService
                .getManagerMonthlyReports(
                        "tanaka@example.com", month);

        assertEquals(1, result.members().size());

        var actual = result.members().get(0);

        assertFalse(actual.submitted());
        assertEquals("", actual.goodPoints());
        assertEquals(0, actual.totalCalls());
    }

    // ③ 一般社員は管理者用機能を利用できない
    @Test
    void 一般社員は管理者用月報を取得できない() {

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(member));

        assertThrows(
                AccessDeniedException.class,
                () -> monthlyReportService
                        .getManagerMonthlyReports(
                                "sato@example.com", month));

        verifyNoInteractions(
                monthlyReportRepository,
                monthlySummaryService);
    }

    // ④ チーム未所属の管理者は利用できない
    @Test
    void チーム未所属の管理者は取得できない() {

        manager.setTeam(null);

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        assertThrows(
                IllegalStateException.class,
                () -> monthlyReportService
                        .getManagerMonthlyReports(
                                "tanaka@example.com", month));

        verifyNoInteractions(
                monthlyReportRepository,
                monthlySummaryService);
    }

    // setterがないIDをテスト用に設定する
    private void setId(Object target, Long id) throws Exception {

        Field field = target.getClass()
                .getDeclaredField("id");

        field.setAccessible(true);
        field.set(target, id);
    }
}
