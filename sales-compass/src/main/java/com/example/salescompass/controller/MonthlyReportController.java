
package com.example.salescompass.controller;

import java.security.Principal;
import java.time.YearMonth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.salescompass.service.MonthlyReportService;
import com.example.salescompass.service.MonthlySummaryService;

@Controller
public class MonthlyReportController {

    private final MonthlyReportService monthlyReportService;
    private final MonthlySummaryService monthlySummaryService;

    public MonthlyReportController(
            MonthlyReportService monthlyReportService,
            MonthlySummaryService monthlySummaryService) {

        this.monthlyReportService = monthlyReportService;
        this.monthlySummaryService = monthlySummaryService;
    }

    // F08：月報作成・編集
    @GetMapping("/monthly-reports/edit")
    public String showEditForm(
            @RequestParam(required = false) String month,
            Principal principal,
            Model model) {

        // ① 対象月を設定する
        YearMonth targetMonth = parseMonth(month);

        // ② 月報データを取得する
        var report = monthlyReportService.findMyReport(
                principal.getName(),
                targetMonth);

        // ③ 当月と前月の営業実績を取得する
        var comparison =
                monthlySummaryService.getMonthlyComparison(
                        principal.getName(),
                        targetMonth);

        // ④ HTMLに必要なデータを渡す
        model.addAttribute("report", report);

        model.addAttribute(
                "summary",
                comparison.current());

        model.addAttribute(
                "comparison",
                comparison);

        model.addAttribute(
                "selectedMonth",
                targetMonth.toString());

        // ⑤ 月報作成・編集画面を表示する
        return "monthly-report";
    }

    // F08：月報保存
    @PostMapping("/monthly-reports")
    public String saveReport(
            @RequestParam String month,
            @RequestParam(defaultValue = "") String goodPoints,
            @RequestParam(defaultValue = "") String challenges,
            @RequestParam(defaultValue = "") String nextMonthGoals,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        YearMonth targetMonth = YearMonth.parse(month);

        monthlyReportService.saveMyReport(
                principal.getName(),
                targetMonth,
                goodPoints,
                challenges,
                nextMonthGoals);

        redirectAttributes.addFlashAttribute(
                "successMessage", "月報を保存しました。");

        return "redirect:/monthly-reports/edit?month="
                + targetMonth;
    }

    // F09：自分の月報履歴
    @GetMapping("/monthly-reports")
    public String showReportHistory(
            Principal principal,
            Model model) {

        model.addAttribute(
                "reports",
                monthlyReportService.findMyReportHistory(
                        principal.getName()));

        return "monthly-report-list";
    }

    // F10：管理者用チーム月報一覧
    @GetMapping("/manager/monthly-reports")
    public String showManagerReports(
            @RequestParam(required = false) String month,
            Principal principal,
            Model model) {

        YearMonth targetMonth = parseMonth(month);

        model.addAttribute(
                "data",
                monthlyReportService.getManagerMonthlyReports(
                        principal.getName(), targetMonth));

        model.addAttribute(
                "selectedMonth",
                targetMonth.toString());

        return "manager-monthly-reports";
    }

    // 対象月の文字列をYearMonthに変換する
    private YearMonth parseMonth(String month) {

        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }

        return YearMonth.parse(month);
    }
}
