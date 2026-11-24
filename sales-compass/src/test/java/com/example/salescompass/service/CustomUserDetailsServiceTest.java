
package com.example.salescompass.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.example.salescompass.entity.User;
import com.example.salescompass.repository.UserRepository;

class CustomUserDetailsServiceTest {

    // T01：登録済みユーザーのメールアドレスを取得できるか
    @Test
    void testLoadUserByUsername() {

        // テスト用Repositoryを作成
        UserRepository userRepository = mock(UserRepository.class);

        // テスト用社員を作成
        User user = new User();
        user.setEmail("sato@example.com");
        user.setPassword("testPassword");
        user.setRole("USER");

        // Repositoryが社員を返すように設定
        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        // テスト対象のServiceを作成
        CustomUserDetailsService service =
                new CustomUserDetailsService(userRepository);

        // メソッドを実行
        UserDetails result =
                service.loadUserByUsername("sato@example.com");

        // メールアドレスを確認
        assertEquals("sato@example.com", result.getUsername());
    }

    // T02：パスワードと権限が正しく設定されるか
    @Test
    void testUserDetails() {

        UserRepository userRepository = mock(UserRepository.class);

        User user = new User();
        user.setEmail("sato@example.com");
        user.setPassword("testPassword");
        user.setRole("USER");

        when(userRepository.findByEmail("sato@example.com"))
                .thenReturn(Optional.of(user));

        CustomUserDetailsService service =
                new CustomUserDetailsService(userRepository);

        UserDetails result =
                service.loadUserByUsername("sato@example.com");

        // パスワードが正しく渡されているか
        assertEquals("testPassword", result.getPassword());

        // USER権限が設定されているか
        assertTrue(result.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_USER")));
    }

    // T03：未登録ユーザーの場合は例外が発生するか
    @Test
    void testUserNotFound() {

        UserRepository userRepository = mock(UserRepository.class);

        // 社員が見つからない状況を再現
        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        CustomUserDetailsService service =
                new CustomUserDetailsService(userRepository);

        // 例外が発生することを確認
        assertThrows(
                UsernameNotFoundException.class,
                () -> service.loadUserByUsername("unknown@example.com")
        );
    }
}
