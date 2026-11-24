
package com.example.salescompass.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.CallRecord;

// 営業実績のDB操作を担当するRepository
public interface CallRecordRepository
        extends JpaRepository<CallRecord, Long> {

    // 指定した社員の営業実績を取得
    List<CallRecord> findByUserId(Long userId);

    // 指定したチームの営業実績を取得
    List<CallRecord> findByUserTeamId(Long teamId);
}
