
package com.example.salescompass.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.entity.User;
import com.example.salescompass.repository.UserRepository;
import com.example.salescompass.service.CallRecordService;

@Controller
public class CallRecordController {

    // ① ServiceとRepositoryを保存する
    private final CallRecordService callRecordService;
    private final UserRepository userRepository;

    // ② Springから必要なものを受け取る
    public CallRecordController(
            CallRecordService callRecordService,
            UserRepository userRepository) {

        this.callRecordService = callRecordService;
        this.userRepository = userRepository;
    }

    // F03：営業実績の登録画面を表示する
 // F03：一般社員だけに登録画面を表示する
    @GetMapping("/call-records/new")
    public String showForm(Principal principal) {

        User loginUser = userRepository.findByEmail(principal.getName())
                .orElseThrow();

        if (!"USER".equals(loginUser.getRole())) {
            throw new AccessDeniedException("登録権限がありません");
        }

        return "call-record-form";
    }

    // F03：営業実績を登録する
    @PostMapping("/call-records")
    public String save(
            @ModelAttribute CallRecord callRecord,
            Principal principal) {

        String email = principal.getName();

        callRecordService.saveCallRecord(callRecord, email);

        return "redirect:/call-records/new";
    }

    // F04：営業実績の一覧を表示する
    @GetMapping("/call-records")
    public String showList(Model model, Principal principal) {

        // ログイン中のメールアドレスを取得
        String email = principal.getName();

        // ログイン中の社員情報を取得
        User loginUser = userRepository.findByEmail(email)
                .orElseThrow();

        // ログイン中の社員に応じた実績を取得
        List<CallRecord> records =
                callRecordService.findAllCallRecords(email);

        // HTMLに渡す
        model.addAttribute("callRecords", records);
        model.addAttribute("loginUser", loginUser);

        return "call-record-list";
    }

    // F05：営業実績の編集画面を表示する
    @GetMapping("/call-records/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            Principal principal) {

        String email = principal.getName();

        CallRecord record =
                callRecordService.findCallRecordById(id, email);

        model.addAttribute("callRecord", record);

        return "call-record-edit";
    }

    // F05：営業実績を更新する
    @PostMapping("/call-records/{id}")
    public String update(
            @PathVariable Long id,
            @ModelAttribute CallRecord callRecord,
            Principal principal) {

        String email = principal.getName();

        callRecordService.updateCallRecord(id, callRecord, email);

        return "redirect:/call-records";
    }
}
