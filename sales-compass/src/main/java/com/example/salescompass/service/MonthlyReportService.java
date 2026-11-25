
package com.example.salescompass.service;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.Function;
import java.util.stream.Collectors;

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
    private final MonthlySummaryService monthlySummaryService;

    public MonthlyReportService(
            MonthlyReportRepository monthlyReportRepository,
            UserRepository userRepository,
            MonthlySummaryService monthlySummaryService) {

        this.monthlyReportRepository = monthlyReportRepository;
        this.userRepository = userRepository;
        this.monthlySummaryService = monthlySummaryService;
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

    // F08：月報の新規作成・編集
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

    // F09：自分の月報履歴
    @Transactional(readOnly = true)
    public List<MonthlyReport> findMyReportHistory(String email) {

        User user = findLoginUser(email);
        checkUserRole(user);

        return monthlyReportRepository
                .findByUserIdOrderByTargetMonthDesc(user.getId());
    }

    // F10：管理者がチームの月報と実績を取得
    @Transactional(readOnly = true)
    public ManagerMonthlyReports getManagerMonthlyReports(
            String email, YearMonth month) {

        User manager = findLoginUser(email);

        if (!"MANAGER".equals(manager.getRole())) {
            throw new AccessDeniedException(
                    "管理者のみ利用できます");
        }

        if (manager.getTeam() == null) {
            throw new IllegalStateException(
                    "所属チームがありません");
        }

        Long teamId = manager.getTeam().getId();

        List<User> teamMembers =
                userRepository.findByTeamId(teamId).stream()
                        .filter(user -> "USER".equals(user.getRole()))
                        .toList();

        List<MonthlyReport> reports =
                monthlyReportRepository
                        .findByUserTeamIdAndTargetMonth(teamId, month);

        Map<Long, MonthlyReport> reportsByUserId =
                reports.stream().collect(Collectors.toMap(
                        report -> report.getUser().getId(),
                        Function.identity()
                ));

        var summary =
                monthlySummaryService.getMonthlySummary(email, month);

        Map<Long, MonthlySummaryService.MemberSummary> summaryByUserId =
                summary.members().stream().collect(Collectors.toMap(
                        MonthlySummaryService.MemberSummary::userId,
                        Function.identity()
                ));

        List<MemberMonthlyReport> members =
                teamMembers.stream().map(member -> {

                    MonthlyReport report =
                            reportsByUserId.get(member.getId());

                    var memberSummary =
                            summaryByUserId.get(member.getId());

                    return new MemberMonthlyReport(
                            member.getId(),
                            member.getName(),
                            report != null,
                            report == null ? "" : report.getGoodPoints(),
                            report == null ? "" : report.getChallenges(),
                            report == null ? "" : report.getNextMonthGoals(),
                            memberSummary == null ? 0 : memberSummary.totalCalls(),
                            memberSummary == null ? 0 : memberSummary.totalTalks(),
                            memberSummary == null ? 0 : memberSummary.totalAppointments()
                    );
                }).toList();

        return new ManagerMonthlyReports(
                month,
                manager.getTeam().getName(),
                members
        );
    }

    private User findLoginUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(
                        "ユーザーが見つかりません"));
    }

    private void checkUserRole(User user) {
        if (!"USER".equals(user.getRole())) {
            throw new AccessDeniedException(
                    "月報の操作権限がありません");
        }
    }

    // 管理者用の社員別月報データ
    public record MemberMonthlyReport(
            Long userId,
            String userName,
            boolean submitted,
            String goodPoints,
            String challenges,
            String nextMonthGoals,
            int totalCalls,
            int totalTalks,
            int totalAppointments
    ) {}

    // 管理者用の画面データ
    public record ManagerMonthlyReports(
            YearMonth month,
            String teamName,
            List<MemberMonthlyReport> members
    ) {}
}
