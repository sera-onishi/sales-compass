
package com.example.salescompass.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
    public String showForm(Principal principal, Model model) {

        User loginUser = userRepository.findByEmail(principal.getName())
                .orElseThrow();

        if (!"USER".equals(loginUser.getRole())) {
            throw new AccessDeniedException("登録権限がありません");
        }

        model.addAttribute("callRecord", new CallRecord());
        return "call-record-form";
    }

    // F03：営業実績を登録する
    @PostMapping("/call-records")
    public String save(
            @Valid @ModelAttribute("callRecord") CallRecord callRecord,
            BindingResult bindingResult,
            Principal principal) {

        String email = principal.getName();

        if (bindingResult.hasErrors()) {
            User loginUser = userRepository.findByEmail(email).orElseThrow();
            if (!"USER".equals(loginUser.getRole())) {
                throw new AccessDeniedException("登録権限がありません");
            }
            return "call-record-form";
        }

        callRecordService.saveCallRecord(callRecord, email);

        return "redirect:/call-records/new";
    }

    // F04：営業実績の一覧を表示する
    @GetMapping("/call-records")
    public String showList(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String period,
            Model model,
            Principal principal) {

        String email = principal.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        String selectedPeriod =
                period == null ? "today" : period;

        List<CallRecord> records =
                callRecordService.findAllCallRecords(
                        email, userId, selectedPeriod);

        model.addAttribute("callRecords", records);
        model.addAttribute("loginUser", user);
        model.addAttribute("selectedUserId", userId);
        model.addAttribute("selectedPeriod", selectedPeriod);

        // 管理者の場合、所属チームの社員一覧を取得
        if ("MANAGER".equals(user.getRole())) {

            if (user.getTeam() == null) {
                throw new IllegalStateException(
                        "所属チームがありません");
            }

            List<User> teamMembers = userRepository.findByTeamId(
                    user.getTeam().getId());

            model.addAttribute("teamMembers", teamMembers);
        }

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
        model.addAttribute("recordId", id);

        return "call-record-edit";
    }

    // F05：営業実績を更新する
    @PostMapping("/call-records/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("callRecord") CallRecord callRecord,
            BindingResult bindingResult,
            Model model,
            Principal principal) {

        String email = principal.getName();

        if (bindingResult.hasErrors()) {
            // エラー時も編集権限を確認し、URLのIDを使用する。
            callRecordService.findCallRecordById(id, email);
            model.addAttribute("recordId", id);
            return "call-record-edit";
        }

        callRecordService.updateCallRecord(id, callRecord, email);

        return "redirect:/call-records";
    }
}
