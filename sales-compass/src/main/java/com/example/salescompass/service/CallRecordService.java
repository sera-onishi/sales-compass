package com.example.salescompass.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.repository.CallRecordRepository;


@Service
//サービスクラスを作る
public class CallRecordService{
	
	 // ① フィールド Repositoryの参照を保存する場所を作る　
	private final CallRecordRepository callRecordRepository;
	
	// ② コンストラクタ SpringからRepositoryの参照を受け取る、保存する
	public CallRecordService(CallRecordRepository repository) {
		this.callRecordRepository = repository;
	}
	
	// ③ 保存した参照先を使った処理を書くF03の処理　営業実績を保存する処理
	public CallRecord saveCallRecord(CallRecord callRecord) {
        return callRecordRepository.save(callRecord);
        //. → その参照先の　
        //callRecordRepositoryが参照しているRepositoryのsave(callRecord)を呼び出す
    }
	
	//③F04の処理　営業実績の一覧を取得する処理
	public List<CallRecord> findAllCallRecords() {
		return callRecordRepository.findAll();
	}
	
	//③F05　コントローラから受け取ったIDをもとに実績を取得する処理
	public CallRecord findCallRecordById(Long id) {
	    return callRecordRepository.findById(id).orElseThrow();
	}
	
	@Transactional
	public void updateCallRecord(Long id, CallRecord callRecord) {

	    CallRecord existingRecord = callRecordRepository.findById(id)
	            .orElseThrow();

	    existingRecord.setActivityDate(callRecord.getActivityDate());
	    existingRecord.setCallCount(callRecord.getCallCount());
	    existingRecord.setPresidentTalkCount(callRecord.getPresidentTalkCount());
	    existingRecord.setAppointmentCount(callRecord.getAppointmentCount());

	    callRecordRepository.save(existingRecord);
	}
}