
package com.example.salescompass.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.salescompass.entity.User;
import com.example.salescompass.repository.UserRepository;

@Controller
public class HomeController {

    private final UserRepository userRepository;

    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/home")
    public String showHome(
            Principal principal,
            Model model) {

        // ログイン中のユーザーを取得
        User loginUser = userRepository
                .findByEmail(principal.getName())
                .orElseThrow();

        // HTMLにユーザー情報を渡す
        model.addAttribute("loginUser", loginUser);

        // ホーム画面を表示
        return "home";
    }
}
