
package com.example.salescompass.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.CallRecordRepository;
import com.example.salescompass.repository.UserRepository;

@Service
public class MonthlySummaryService {

    private final CallRecordRepository callRecordRepository;
    private final UserRepository userRepository;

    public MonthlySummaryService(
            CallRecordRepository callRecordRepository,
            UserRepository userRepository) {
        this.callRecordRepository = callRecordRepository;
        this.userRepository = userRepository;
    }

    public MonthlySummary getMonthlySummary(
            String email, YearMonth month) {

        User loginUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(
                        "ユーザーが見つかりません"));

        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.plusMonths(1).atDay(1);

        List<CallRecord> records;
        boolean manager = "MANAGER".equals(loginUser.getRole());

        if (manager) {
            if (loginUser.getTeam() == null) {
                throw new IllegalStateException(
                        "所属チームがありません");
            }

            records = callRecordRepository
                    .findByUserTeamIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
                            loginUser.getTeam().getId(),
                            startDate,
                            endDate);

        } else if ("USER".equals(loginUser.getRole())) {

            records = callRecordRepository
                    .findByUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
                            loginUser.getId(),
                            startDate,
                            endDate);

        } else {
            throw new AccessDeniedException("閲覧権限がありません");
        }

        int totalCalls = 0;
        int totalTalks = 0;
        int totalAppointments = 0;

        // 社員IDごとに集計結果を保存する
        Map<Long, int[]> totalsByUser = new LinkedHashMap<>();
        Map<Long, String> namesByUser = new LinkedHashMap<>();

        for (CallRecord record : records) {

            int calls = safeValue(record.getCallCount());
            int talks = safeValue(record.getPresidentTalkCount());
            int appointments = safeValue(record.getAppointmentCount());

            totalCalls += calls;
            totalTalks += talks;
            totalAppointments += appointments;

            if (manager && record.getUser() != null) {

                User owner = record.getUser();
                Long userId = owner.getId();

                if (userId != null) {
                    int[] totals = totalsByUser.computeIfAbsent(
                            userId, id -> new int[3]);

                    totals[0] += calls;
                    totals[1] += talks;
                    totals[2] += appointments;

                    namesByUser.put(userId, owner.getName());
                }
            }
        }

        List<MemberSummary> members = new ArrayList<>();

        if (manager) {
            for (Map.Entry<Long, int[]> entry
                    : totalsByUser.entrySet()) {

                Long userId = entry.getKey();
                int[] totals = entry.getValue();

                members.add(new MemberSummary(
                        userId,
                        namesByUser.get(userId),
                        totals[0],
                        totals[1],
                        totals[2]));
            }

            members.sort(
                    Comparator.comparing(MemberSummary::userId));
        }

        return new MonthlySummary(
                month,
                manager,
                manager ? loginUser.getTeam().getName() : null,
                totalCalls,
                totalTalks,
                totalAppointments,
                members);
    }

    private int safeValue(Integer value) {
        return value == null ? 0 : value;
    }

    // 担当者別の月間実績
    public record MemberSummary(
            Long userId,
            String userName,
            int totalCalls,
            int totalTalks,
            int totalAppointments) {
    }

    // 月間集計全体
    public record MonthlySummary(
            YearMonth month,
            boolean manager,
            String teamName,
            int totalCalls,
            int totalTalks,
            int totalAppointments,
            List<MemberSummary> members) {
    }
    
 // F07：当月と前月の実績を比較する
    public MonthlyComparison getMonthlyComparison(
            String email, YearMonth month) {

        // 当月の実績を取得
        MonthlySummary current =
                getMonthlySummary(email, month);

        // 前月の実績を取得
        MonthlySummary previous =
                getMonthlySummary(email, month.minusMonths(1));

        // 比較結果を作成
        return new MonthlyComparison(
                current,
                previous,
                current.totalCalls() - previous.totalCalls(),
                current.totalTalks() - previous.totalTalks(),
                current.totalAppointments()
                        - previous.totalAppointments());
    }

    // F07：比較結果をまとめるデータ
    public record MonthlyComparison(
            MonthlySummary current,
            MonthlySummary previous,
            int callsDifference,
            int talksDifference,
            int appointmentsDifference) {
    }
}
