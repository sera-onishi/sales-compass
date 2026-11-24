
package com.example.salescompass.service;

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

	// ① Repositoryの参照を保存するフィールド
	private final CallRecordRepository callRecordRepository;
	private final UserRepository userRepository;

	// ② SpringからRepositoryを受け取る
	public CallRecordService(
			CallRecordRepository callRecordRepository,
			UserRepository userRepository) {

		this.callRecordRepository = callRecordRepository;
		this.userRepository = userRepository;
	}

	// ③ メールアドレスからログイン中の社員を取得する
	private User findLoginUser(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new NoSuchElementException("ユーザーが見つかりません"));
	}

	// F03：一般社員だけが営業実績を登録できる
	public CallRecord saveCallRecord(
			CallRecord callRecord, String email) {

		User loginUser = findLoginUser(email);

		// 管理者は営業実績を登録できない
		if (!"USER".equals(loginUser.getRole())) {
			throw new AccessDeniedException("登録権限がありません");
		}

		// 登録した社員を営業実績に紐づける
		callRecord.setUser(loginUser);

		return callRecordRepository.save(callRecord);
	}

	// F04：ログイン中の社員に応じた一覧を取得する
	public List<CallRecord> findAllCallRecords(String email) {

		User loginUser = findLoginUser(email);

		if ("MANAGER".equals(loginUser.getRole())) {

			if (loginUser.getTeam() == null) {
				throw new IllegalStateException("所属チームがありません");
			}

			return callRecordRepository.findByUserTeamId(
					loginUser.getTeam().getId());
		}

		return callRecordRepository.findByUserId(
				loginUser.getId());
	}

	// F05：自分の営業実績だけをIDで取得する
	public CallRecord findCallRecordById(Long id, String email) {

		User loginUser = findLoginUser(email);

		CallRecord record = callRecordRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("営業実績が見つかりません"));

		// 登録者が存在し、ログイン中のユーザー本人の実績なら取得する
		if (record.getUser() != null
				&& record.getUser().getId().equals(loginUser.getId())) {
			return record;
		}

		// 他人の営業実績は編集画面を開けない
		throw new AccessDeniedException("編集権限がありません");
	}

	// F05：自分の営業実績だけ編集する
	@Transactional
	public void updateCallRecord(
			Long id, CallRecord callRecord, String email) {

		User loginUser = findLoginUser(email);

		CallRecord existingRecord = callRecordRepository.findById(id)
				.orElseThrow(() -> new NoSuchElementException("営業実績が見つかりません"));

		// 他人の営業実績は編集できない
		if (existingRecord.getUser() == null
				|| !existingRecord.getUser().getId()
						.equals(loginUser.getId())) {

			throw new AccessDeniedException("編集権限がありません");
		}

		existingRecord.setActivityDate(callRecord.getActivityDate());
		existingRecord.setCallCount(callRecord.getCallCount());
		existingRecord.setPresidentTalkCount(
				callRecord.getPresidentTalkCount());
		existingRecord.setAppointmentCount(
				callRecord.getAppointmentCount());

		callRecordRepository.save(existingRecord);
	}
}
