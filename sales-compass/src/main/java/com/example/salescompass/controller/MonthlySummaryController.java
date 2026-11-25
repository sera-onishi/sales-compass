
package com.example.salescompass.controller;

import java.security.Principal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.salescompass.service.MonthlySummaryService;

@Controller
public class MonthlySummaryController {

    private final MonthlySummaryService monthlySummaryService;

    public MonthlySummaryController(
            MonthlySummaryService monthlySummaryService) {

        this.monthlySummaryService = monthlySummaryService;
    }

    // F06：月間実績集計画面を表示する
    @GetMapping("/monthly-summary")
    public String showMonthlySummary(
            @RequestParam(required = false) String month,
            Principal principal,
            Model model) {

        // ① 対象月を設定（指定がなければ当月）
        YearMonth targetMonth = YearMonth.now();

        if (month != null && !month.isBlank()) {
            try {
                targetMonth = YearMonth.parse(month);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "対象月の形式が正しくありません", e);
            }
        }

        // ② Serviceに集計を依頼する
        var summary = monthlySummaryService.getMonthlySummary(
                principal.getName(),
                targetMonth);

        // ③ 集計結果をHTMLへ渡す
        model.addAttribute("summary", summary);
        model.addAttribute(
                "selectedMonth",
                targetMonth.toString());

        // ④ 表示するHTMLを指定する
        return "monthly-summary";
    }
}
