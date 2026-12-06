
package com.example.salescompass.service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.CallRecordRepository;
import com.example.salescompass.repository.UserRepository;

@Service
public class CallRecordService {

    private final CallRecordRepository callRecordRepository;
    private final UserRepository userRepository;

    public CallRecordService(
            CallRecordRepository callRecordRepository,
            UserRepository userRepository) {

        this.callRecordRepository = callRecordRepository;
        this.userRepository = userRepository;
    }

    private User findLoginUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException(
                        "ユーザーが見つかりません"));
    }

    // F03：一般社員だけ営業実績を登録
    public CallRecord saveCallRecord(
            CallRecord callRecord, String email) {

        User loginUser = findLoginUser(email);

        if (!"USER".equals(loginUser.getRole())) {
            throw new AccessDeniedException(
                    "登録権限がありません");
        }

        callRecord.setUser(loginUser);
        return callRecordRepository.save(callRecord);
    }

    // F04：従来の一覧取得
    public List<CallRecord> findAllCallRecords(String email) {
        return findAllCallRecords(email, null, "all");
    }

    // F06：担当者・期間による絞り込み
    public List<CallRecord> findAllCallRecords(
            String email, Long userId, String period) {

        User loginUser = findLoginUser(email);
        boolean manager = "MANAGER".equals(loginUser.getRole());
        if (manager && loginUser.getTeam() == null) {
            throw new IllegalStateException("所属チームがありません");
        }
        if (!manager && !"USER".equals(loginUser.getRole())) {
            throw new AccessDeniedException("閲覧権限がありません");
        }

        String selectedPeriod = period == null ? "today" : period;
        LocalDate today = LocalDate.now();
        LocalDate startDate;
        LocalDate endDate;
        List<CallRecord> records;
        if ("all".equals(selectedPeriod)) {
            // 全期間の指定時だけ期間制限なし。担当者の条件はDBで適用する。
            if (manager) {
                Long teamId = loginUser.getTeam().getId();
                records = userId == null
                        ? callRecordRepository.findByUserTeamId(teamId)
                        : callRecordRepository.findByUserTeamIdAndUserId(teamId, userId);
            } else {
                records = callRecordRepository.findByUserId(loginUser.getId());
            }
        } else {
            if ("today".equals(selectedPeriod)) {
                startDate = today;
                endDate = today.plusDays(1);
            } else if ("month".equals(selectedPeriod)) {
                YearMonth month = YearMonth.from(today);
                startDate = month.atDay(1);
                endDate = month.plusMonths(1).atDay(1);
            } else {
                return List.of();
            }
            if (manager) {
                Long teamId = loginUser.getTeam().getId();
                records = userId == null
                        ? callRecordRepository.findByUserTeamIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(teamId, startDate, endDate)
                        : callRecordRepository.findByUserTeamIdAndUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(teamId, userId, startDate, endDate);
            } else {
                // 一般社員はリクエストのuserIdに関係なく、自分の記録だけを取得する。
                records = callRecordRepository.findByUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(loginUser.getId(), startDate, endDate);
            }
        }
        // 既存の表示順と、日付がない旧データを表示しない挙動を維持する。
        return records.stream()
                .filter(record -> record.getActivityDate() != null)
                .sorted(Comparator.comparing(CallRecord::getActivityDate).reversed())
                .toList();
    }

    // F05：自分の営業実績だけ取得
    public CallRecord findCallRecordById(
            Long id, String email) {

        User loginUser = findLoginUser(email);

        CallRecord record = callRecordRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "営業実績が見つかりません"));

        if (record.getUser() != null
                && record.getUser().getId()
                        .equals(loginUser.getId())) {
            return record;
        }

        throw new AccessDeniedException(
                "編集権限がありません");
    }

    // F05：自分の営業実績だけ編集
    @Transactional
    public void updateCallRecord(
            Long id, CallRecord callRecord, String email) {

        User loginUser = findLoginUser(email);

        CallRecord existingRecord =
                callRecordRepository.findById(id)
                        .orElseThrow(() ->
                                new NoSuchElementException(
                                        "営業実績が見つかりません"));

        if (existingRecord.getUser() == null
                || !existingRecord.getUser().getId()
                        .equals(loginUser.getId())) {

            throw new AccessDeniedException(
                    "編集権限がありません");
        }

        existingRecord.setActivityDate(
                callRecord.getActivityDate());

        existingRecord.setCallCount(
                callRecord.getCallCount());

        existingRecord.setPresidentTalkCount(
                callRecord.getPresidentTalkCount());

        existingRecord.setAppointmentCount(
                callRecord.getAppointmentCount());

        callRecordRepository.save(existingRecord);
    }
}
