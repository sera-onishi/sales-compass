
package com.example.salescompass.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.CallRecord;

public interface CallRecordRepository
        extends JpaRepository<CallRecord, Long> {

    // F04：指定した社員の営業実績を取得
    List<CallRecord> findByUserId(Long userId);

    // F04：指定したチームの営業実績を取得
    List<CallRecord> findByUserTeamId(Long teamId);

    // F06：指定した社員の対象月の営業実績を取得
    List<CallRecord>
            findByUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
                    Long userId,
                    LocalDate startDate,
                    LocalDate endDate);

    // F06：指定したチームの対象月の営業実績を取得
    List<CallRecord>
            findByUserTeamIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
                    Long teamId,
                    LocalDate startDate,
                    LocalDate endDate);
    // 管理者の担当者指定でも所属チームの条件を維持する。
    List<CallRecord> findByUserTeamIdAndUserId(Long teamId, Long userId);

    List<CallRecord> findByUserTeamIdAndUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
            Long teamId, Long userId, LocalDate startDate, LocalDate endDate);
}
