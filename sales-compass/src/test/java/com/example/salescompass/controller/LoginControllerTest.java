
package com.example.salescompass.controller;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LoginControllerTest {

    // T01：ログイン画面の名前が正しく返されるか
    @Test
    void testShowLogin() {

        // テスト対象のControllerを作成
        LoginController controller = new LoginController();

        // ログイン画面を表示するメソッドを実行
        String result = controller.showLogin();

        // 戻り値が「login」であることを確認
        assertEquals("login", result);
    }
}
