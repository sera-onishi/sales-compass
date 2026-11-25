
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
        List<CallRecord> records;

        if ("MANAGER".equals(loginUser.getRole())) {

            if (loginUser.getTeam() == null) {
                throw new IllegalStateException(
                        "所属チームがありません");
            }

            records = callRecordRepository.findByUserTeamId(
                    loginUser.getTeam().getId());

        } else if ("USER".equals(loginUser.getRole())) {

            records = callRecordRepository.findByUserId(
                    loginUser.getId());

        } else {
            throw new AccessDeniedException(
                    "閲覧権限がありません");
        }

        LocalDate today = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(today);

        String selectedPeriod =
                period == null ? "today" : period;

        return records.stream()

                // 管理者のみ担当者で絞り込む
                .filter(record ->
                        !"MANAGER".equals(loginUser.getRole())
                        || userId == null
                        || (record.getUser() != null
                            && userId.equals(
                                    record.getUser().getId())))

                // 期間で絞り込む
                .filter(record -> {
                    LocalDate date = record.getActivityDate();

                    if (date == null) {
                        return false;
                    }

                    return switch (selectedPeriod) {
                        case "today" -> date.equals(today);
                        case "month" ->
                                YearMonth.from(date)
                                        .equals(currentMonth);
                        case "all" -> true;
                        default -> false;
                    };
                })

                // 新しい日付を先に表示
                .sorted(Comparator.comparing(
                        CallRecord::getActivityDate).reversed())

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
