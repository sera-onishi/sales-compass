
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

@Controller
public class MonthlyReportController {

	private final MonthlyReportService monthlyReportService;

	public MonthlyReportController(
			MonthlyReportService monthlyReportService) {
		this.monthlyReportService = monthlyReportService;
	}

	// 月報の入力・編集画面
	@GetMapping("/monthly-reports/edit")
	public String showEditForm(
			@RequestParam(required = false) String month,
			Principal principal,
			Model model) {

		YearMonth targetMonth = parseMonth(month);

		var report = monthlyReportService.findMyReport(
				principal.getName(), targetMonth);

		model.addAttribute("report", report);
		model.addAttribute("selectedMonth", targetMonth.toString());

		return "monthly-report";
	}

	// 月報の保存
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
	
	private YearMonth parseMonth(String month) {
	    if (month == null || month.isBlank()) {
	        return YearMonth.now();
	    }

	    return YearMonth.parse(month);
	}
}
