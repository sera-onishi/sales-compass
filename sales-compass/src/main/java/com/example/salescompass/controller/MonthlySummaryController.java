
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

    // F06・F07：月間実績と前月比較を表示する
    @GetMapping("/monthly-summary")
    public String showMonthlySummary(
            @RequestParam(required = false) String month,
            Principal principal,
            Model model) {

        // ① 対象月を設定する
        YearMonth targetMonth = YearMonth.now();

        if (month != null && !month.isBlank()) {
            try {
                targetMonth = YearMonth.parse(month);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException(
                        "対象月の形式が正しくありません", e);
            }
        }

        // ② 当月と前月の実績を取得・比較する
        var comparison =
                monthlySummaryService.getMonthlyComparison(
                        principal.getName(),
                        targetMonth);

        // ③ HTMLに必要なデータを渡す
        model.addAttribute(
                "summary",
                comparison.current());

        model.addAttribute(
                "comparison",
                comparison);

        model.addAttribute(
                "selectedMonth",
                targetMonth.toString());

        // ④ HTMLを表示する
        return "monthly-summary";
    }
}
