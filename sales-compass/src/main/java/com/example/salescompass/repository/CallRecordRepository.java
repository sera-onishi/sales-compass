package com.example.salescompass.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.CallRecord;

//CallRecordRepository という名前の、DB操作の窓口となるインターフェースを定義します。
//その窓口では、JpaRepository が用意している操作を引き継ぎます
//操作対象は CallRecord というEntityで、そのIDの型は Long
public interface CallRecordRepository
        extends JpaRepository<CallRecord, Long> {

}