
package com.example.salescompass.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.salescompass.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    // メールアドレスからユーザーを取得
    Optional<User> findByEmail(String email);

    // F06：指定したチームに所属する社員を取得
    List<User> findByTeamId(Long teamId);
}
