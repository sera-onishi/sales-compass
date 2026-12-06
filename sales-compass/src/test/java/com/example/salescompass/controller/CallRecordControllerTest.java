
package com.example.salescompass.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.BeanPropertyBindingResult;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.UserRepository;
import com.example.salescompass.service.CallRecordService;

class CallRecordControllerTest {

    // テスト用のログインユーザーを作る
    private Principal createPrincipal() {
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("sato@example.com");
        return principal;
    }

    // T01：一般社員に登録画面の名前が正しく返されるか
    @Test
    void testShowForm() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);

        User user = new User();
        user.setRole("USER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        String result = controller.showForm(createPrincipal(), mock(Model.class));

        assertEquals("call-record-form", result);
    }

    // T02：Serviceの保存処理が呼び出されるか
    @Test
    void testSave() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        CallRecord record = new CallRecord();

        controller.save(record, mock(BindingResult.class), createPrincipal());

        verify(service).saveCallRecord(record, "sato@example.com");
    }

    // T03：登録後のリダイレクト先が正しいか
    @Test
    void testSaveRedirect() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        CallRecord record = new CallRecord();

        String result = controller.save(record, mock(BindingResult.class), createPrincipal());

        assertEquals("redirect:/call-records/new", result);
    }


    // T05：Serviceの一覧取得処理が呼び出されるか
    @Test
    void testShowListCallsService() {

        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        User user = new User();
        user.setRole("USER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        controller.showList(null, null, model, createPrincipal());

        verify(service).findAllCallRecords(
                "sato@example.com", null, "today");
    }

    // T06：取得した営業実績がModelに渡されるか
    @Test
    void testShowListAddsRecordsToModel() {

        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        User user = new User();
        user.setRole("USER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        List<CallRecord> records = new ArrayList<>();
        records.add(new CallRecord());
        records.add(new CallRecord());
        records.add(new CallRecord());

        when(service.findAllCallRecords(
                "sato@example.com", null, "today"))
                .thenReturn(records);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        controller.showList(null, null, model, createPrincipal());

        verify(model).addAttribute("callRecords", records);
    }

    // T07：一覧画面の名前が正しく返されるか
    @Test
    void testShowListViewName() {

        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        User user = new User();
        user.setRole("USER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        String result = controller.showList(
                null, null, model, createPrincipal());

        assertEquals("call-record-list", result);
    }

    // T08：営業実績が0件でも正常に処理できるか
    @Test
    void testShowListWhenEmpty1() {

        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        User user = new User();
        user.setRole("USER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        List<CallRecord> records = new ArrayList<>();

        when(service.findAllCallRecords(
                "sato@example.com", null, "today"))
                .thenReturn(records);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        String result = controller.showList(
                null, null, model, createPrincipal());

        verify(model).addAttribute("callRecords", records);
        assertEquals("call-record-list", result);
    }


    // T09：編集対象のIDでServiceの取得処理が呼び出されるか
    @Test
    void testShowEditFormCallsService() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        controller.showEditForm(1L, model, createPrincipal());

        verify(service).findCallRecordById(1L, "sato@example.com");
    }

    // T10：取得した営業実績がModelに渡されるか
    @Test
    void testShowEditFormAddsRecordToModel() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        CallRecord record = new CallRecord();

        when(service.findCallRecordById(1L, "sato@example.com"))
                .thenReturn(record);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        controller.showEditForm(1L, model, createPrincipal());

        verify(model).addAttribute("callRecord", record);
    }

    // T11：編集画面の名前が正しく返されるか
    @Test
    void testShowEditFormViewName() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);
        Model model = mock(Model.class);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        String result =
                controller.showEditForm(1L, model, createPrincipal());

        assertEquals("call-record-edit", result);
    }

    // T12：Serviceの更新処理が呼び出されるか
    @Test
    void testUpdateCallsService() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        CallRecord record = new CallRecord();

        controller.update(1L, record, mock(BindingResult.class), mock(Model.class), createPrincipal());

        verify(service).updateCallRecord(
                1L, record, "sato@example.com");
    }

    // T13：更新後のリダイレクト先が正しいか
    @Test
    void testUpdateRedirect() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository userRepository = mock(UserRepository.class);

        CallRecordController controller =
                new CallRecordController(service, userRepository);

        CallRecord record = new CallRecord();

        String result =
                controller.update(1L, record, mock(BindingResult.class), mock(Model.class), createPrincipal());

        assertEquals("redirect:/call-records", result);
    }
    @Test
    void invalidSaveDoesNotCallService() {
        CallRecordService service = mock(CallRecordService.class);
        UserRepository users = mock(UserRepository.class);
        User user = new User();
        user.setRole("USER");
        when(users.findByEmail("sato@example.com")).thenReturn(Optional.of(user));
        CallRecord record = new CallRecord();
        BindingResult errors = new BeanPropertyBindingResult(record, "callRecord");
        errors.rejectValue("callCount", "Min");
        assertEquals("call-record-form", new CallRecordController(service, users)
                .save(record, errors, createPrincipal()));
        verify(service, never()).saveCallRecord(any(), anyString());
    }

    @Test
    void invalidUpdateChecksOwnershipAndDoesNotSave() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecord record = new CallRecord();
        BindingResult errors = new BeanPropertyBindingResult(record, "callRecord");
        errors.rejectValue("callCount", "Min");
        Model model = mock(Model.class);
        assertEquals("call-record-edit", new CallRecordController(service, mock(UserRepository.class))
                .update(1L, record, errors, model, createPrincipal()));
        verify(service).findCallRecordById(1L, "sato@example.com");
        verify(service, never()).updateCallRecord(anyLong(), any(), anyString());
        verify(model).addAttribute("recordId", 1L);
    }
}
