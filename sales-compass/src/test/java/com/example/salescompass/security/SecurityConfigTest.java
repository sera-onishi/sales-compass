
package com.example.salescompass.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

class SecurityConfigTest {

    private UsernamePasswordAuthenticationToken user;
    private UsernamePasswordAuthenticationToken manager;

    @BeforeEach
    void setUp() {

        user = new UsernamePasswordAuthenticationToken(
                "sato@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        manager = new UsernamePasswordAuthenticationToken(
                "tanaka@example.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_MANAGER"))
        );
    }

    @Test
    void 一般社員の権限名を確認できる() {
        assertEquals(
                "ROLE_USER",
                user.getAuthorities().iterator().next().getAuthority()
        );
    }

    @Test
    void 管理者の権限名を確認できる() {
        assertEquals(
                "ROLE_MANAGER",
                manager.getAuthorities().iterator().next().getAuthority()
        );
    }
}
