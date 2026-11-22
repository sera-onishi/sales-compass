package com.example.salescompass.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.ui.Model;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.service.CallRecordService;




class CallRecordControllerTest {

	 // T01：登録画面の名前が正しく返されるか
    @Test
    void testShowForm() {
        CallRecordController controller = new CallRecordController(null);

        String result = controller.showForm();

        assertEquals("call-record-form", result);
    }

    // T02：Serviceの保存処理が呼び出されるか
    @Test
    void testSave() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecordController controller = new CallRecordController(service);
        CallRecord callRecord = new CallRecord();

        controller.save(callRecord);

        verify(service).saveCallRecord(callRecord);
    }

    // T03：登録後のリダイレクト先が正しいか
    @Test
    void testSaveRedirect() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecordController controller = new CallRecordController(service);
        CallRecord callRecord = new CallRecord();

        String result = controller.save(callRecord);

        assertEquals("redirect:/call-records/new", result);
    }

    // T05：Serviceの一覧取得処理が呼び出されるか
    @Test
    void testShowListCallsService() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecordController controller = new CallRecordController(service);
        Model model = mock(Model.class);

        controller.showList(model);

        verify(service).findAllCallRecords();
    }

    // T06：取得した営業実績がModelに渡されるか
    @Test
    void testShowListAddsRecordsToModel() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecordController controller = new CallRecordController(service);
        Model model = mock(Model.class);

        List<CallRecord> records = new ArrayList<>();
        records.add(new CallRecord());
        records.add(new CallRecord());
        records.add(new CallRecord());

        when(service.findAllCallRecords()).thenReturn(records);

        controller.showList(model);

        verify(model).addAttribute("callRecords", records);
    }

    // T07：一覧画面の名前が正しく返されるか
    @Test
    void testShowListViewName() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecordController controller = new CallRecordController(service);
        Model model = mock(Model.class);

        String result = controller.showList(model);

        assertEquals("call-record-list", result);
    }

    // T08：営業実績が0件でも正常に処理できるか
    @Test
    void testShowListWhenEmpty() {
        CallRecordService service = mock(CallRecordService.class);
        CallRecordController controller = new CallRecordController(service);
        Model model = mock(Model.class);

        List<CallRecord> records = new ArrayList<>();

        when(service.findAllCallRecords()).thenReturn(records);

        String result = controller.showList(model);

        verify(model).addAttribute("callRecords", records);
        assertEquals("call-record-list", result);
    }
}

