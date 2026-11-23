package com.example.salescompass.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.salescompass.entity.CallRecord;
import com.example.salescompass.service.CallRecordService;



@Controller
public class CallRecordController{
	private final CallRecordService callRecordService;
	
	public CallRecordController(CallRecordService service) {
	    this.callRecordService = service;
	}
	
	//画面に表示する　表示するHTMLの名前を返すからString型
	@GetMapping("/call-records/new")
	public String showForm() {
	    return "call-record-form";
	}
	
	//登録するメソッドを追加
	@PostMapping("/call-records")
	public String save(@ModelAttribute CallRecord callRecord) {

	    // ここにServiceを呼び出す処理を書く
		callRecordService.saveCallRecord(callRecord);

	    // returnは次のステップで書く
		return "redirect:/call-records/new";
	}
	
	//F04の処理　営業実績の一覧を取得する処理の結果を受け取り画面に表示
	@GetMapping("/call-records")// ① 入口
	public String showList(Model model) {// ② メソッドの宣言 以下に実際の処理
		
        // ③ Serviceを呼び出して結果を受け取る
	    List<CallRecord> records = callRecordService.findAllCallRecords();
	    // ④ HTMLに渡すデータを登録　モデルの箱にいれる
	    model.addAttribute("callRecords", records);
	    // ⑤ 営業実績のListを返しているのではなく、「call-record-list.htmlを表示してね」という指示として、HTMLの名前を返している
	    return "call-record-list";
	}
	
	//F05の処理　画面から編集したい画面をURLで受け取りIDを抽出する
	@GetMapping("/call-records/{id}/edit")
	public String showEditForm(@PathVariable Long id, Model model) {

	    // ServiceにIDを渡して営業実績を取得する
		CallRecord record = callRecordService.findCallRecordById(id);
		//取得した営業実績をModelに入れる
		model.addAttribute("callRecord", record);
        //編集画面のテンプレート名を返す
	    return "call-record-edit";
	}
	
	//F05の処理　変更画面を入力して保存する
	@PostMapping("/call-records/{id}")
	public String update(@PathVariable Long id,
	                     @ModelAttribute CallRecord callRecord) {

	    //Serviceに更新を依頼する。
		callRecordService.updateCallRecord(id, callRecord);

	    //更新後、/call-records にアクセスし直してね
		return "redirect:/call-records";
	}
}
	
