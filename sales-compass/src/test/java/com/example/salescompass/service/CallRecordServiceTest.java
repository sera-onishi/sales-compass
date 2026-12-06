
package com.example.salescompass.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.entity.Team;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.CallRecordRepository;
import com.example.salescompass.repository.UserRepository;

class CallRecordServiceTest {

    // テスト用の一般社員を作成
    private User createUser() {
        User user = mock(User.class);

        when(user.getId()).thenReturn(1L);
        when(user.getEmail()).thenReturn("sato@example.com");
        when(user.getRole()).thenReturn("USER");

        return user;
    }

    // テスト用の管理者を作成
    private User createManager() {
        Team team = mock(Team.class);
        when(team.getId()).thenReturn(1L);

        User manager = mock(User.class);

        when(manager.getId()).thenReturn(2L);
        when(manager.getEmail()).thenReturn("tanaka@example.com");
        when(manager.getRole()).thenReturn("MANAGER");
        when(manager.getTeam()).thenReturn(team);

        return manager;
    }

    // T01：一般社員が架電記録を登録できるか
    @Test
    void testSaveCallRecord() {
        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User user = createUser();
        CallRecord record = new CallRecord();

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));
        when(recordRepository.save(record)).thenReturn(record);

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        CallRecord result =
                service.saveCallRecord(record, "sato@example.com");

        assertSame(record, result);
        verify(recordRepository).save(record);
    }

    // T02：登録した記録がログインユーザーに紐づくか
    @Test
    void testSaveCallRecordSetsUser() {
        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User user = createUser();
        CallRecord record = new CallRecord();

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        service.saveCallRecord(record, "sato@example.com");

        assertSame(user, record.getUser());
    }

    // T03：一般社員は自分の記録だけ取得するか
    @Test
    void testFindAllCallRecordsForUser() {

        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User user = createUser();

        CallRecord record = new CallRecord();
        record.setActivityDate(LocalDate.of(2026, 11, 24));

        List<CallRecord> records = List.of(record);

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(recordRepository.findByUserId(1L))
                .thenReturn(records);

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        List<CallRecord> result =
                service.findAllCallRecords("sato@example.com");

        assertEquals(records, result);
        verify(recordRepository).findByUserId(1L);
    }

    // T04：管理者は同じチームの記録を取得するか
    @Test
    void testFindAllCallRecordsForManager() {

        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User manager = createManager();

        CallRecord record = new CallRecord();
        record.setActivityDate(LocalDate.of(2026, 11, 24));

        List<CallRecord> records = List.of(record);

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        when(recordRepository.findByUserTeamId(1L))
                .thenReturn(records);

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        List<CallRecord> result =
                service.findAllCallRecords("tanaka@example.com");

        assertEquals(records, result);
        verify(recordRepository).findByUserTeamId(1L);
    }

    // T05：管理者は架電記録を登録できないか
    @Test
    void testManagerCannotSaveCallRecord() {
        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User manager = createManager();
        CallRecord record = new CallRecord();

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        assertThrows(AccessDeniedException.class,
                () -> service.saveCallRecord(
                        record, "tanaka@example.com"));

        verify(recordRepository, never())
                .save(any(CallRecord.class));
    }

    // T06：他人の記録の編集画面を開けないか
    @Test
    void testCannotFindOtherUsersRecordForEdit() {
        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User manager = createManager();
        User owner = createUser();

        CallRecord record = new CallRecord();
        record.setUser(owner);

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        when(recordRepository.findById(1L))
                .thenReturn(Optional.of(record));

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        assertThrows(AccessDeniedException.class,
                () -> service.findCallRecordById(
                        1L, "tanaka@example.com"));
    }

    // T07：自分の記録を編集できるか
    @Test
    void testUpdateOwnCallRecord() {
        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User user = createUser();

        CallRecord existingRecord = new CallRecord();
        existingRecord.setUser(user);

        CallRecord updatedRecord = new CallRecord();
        updatedRecord.setActivityDate(LocalDate.of(2026, 11, 24));
        updatedRecord.setCallCount(50);
        updatedRecord.setPresidentTalkCount(10);
        updatedRecord.setAppointmentCount(3);

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        when(recordRepository.findById(1L))
                .thenReturn(Optional.of(existingRecord));

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        service.updateCallRecord(
                1L, updatedRecord, "sato@example.com");

        assertEquals(LocalDate.of(2026, 11, 24),
                existingRecord.getActivityDate());

        assertEquals(50, existingRecord.getCallCount());
        assertEquals(10, existingRecord.getPresidentTalkCount());
        assertEquals(3, existingRecord.getAppointmentCount());

        verify(recordRepository).save(existingRecord);
    }

    // T08：他人の記録を更新できないか
    @Test
    void testCannotUpdateOtherUsersRecord() {
        CallRecordRepository recordRepository =
                mock(CallRecordRepository.class);
        UserRepository userRepository =
                mock(UserRepository.class);

        User manager = createManager();
        User owner = createUser();

        CallRecord record = new CallRecord();
        record.setUser(owner);

        when(userRepository.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        when(recordRepository.findById(1L))
                .thenReturn(Optional.of(record));

        CallRecordService service =
                new CallRecordService(recordRepository, userRepository);

        assertThrows(AccessDeniedException.class,
                () -> service.updateCallRecord(
                        1L, new CallRecord(), "tanaka@example.com"));

        verify(recordRepository, never())
                .save(any(CallRecord.class));
    }

    // T09：一般社員は自分の当日データだけをDBから取得するか
    @Test
    void employeeTodayUsesDateRangeAndIgnoresRequestedUser() {

        CallRecordRepository records =
                mock(CallRecordRepository.class);
        UserRepository users =
                mock(UserRepository.class);

        User user = createUser();

        when(users.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        LocalDate today = LocalDate.now();

        CallRecordService service =
                new CallRecordService(records, users);

        service.findAllCallRecords(
                "sato@example.com", 99L, "today");

        verify(records)
                .findByUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
                        1L, today, today.plusDays(1));

        verify(records, never()).findByUserId(anyLong());
    }

    // T10：管理者は所属チーム・担当者・期間を指定して取得するか
    @Test
    void managerMonthUsesTeamUserAndDateRange() {

        CallRecordRepository records =
                mock(CallRecordRepository.class);
        UserRepository users =
                mock(UserRepository.class);

        User manager = createManager();

        when(users.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        LocalDate start = LocalDate.now().withDayOfMonth(1);

        CallRecordService service =
                new CallRecordService(records, users);

        service.findAllCallRecords(
                "tanaka@example.com", 99L, "month");

        verify(records)
                .findByUserTeamIdAndUserIdAndActivityDateGreaterThanEqualAndActivityDateLessThan(
                        1L, 99L, start, start.plusMonths(1));

        verify(records, never()).findByUserTeamId(anyLong());
    }

    // T11：全期間を指定しても所属チームの条件が維持されるか
    @Test
    void managerAllWithUserRetainsTeamCondition() {

        CallRecordRepository records =
                mock(CallRecordRepository.class);
        UserRepository users =
                mock(UserRepository.class);

        User manager = createManager();

        when(users.findByEmail("tanaka@example.com"))
                .thenReturn(Optional.of(manager));

        CallRecordService service =
                new CallRecordService(records, users);

        service.findAllCallRecords(
                "tanaka@example.com", 99L, "all");

        verify(records)
                .findByUserTeamIdAndUserId(1L, 99L);
    }
}
