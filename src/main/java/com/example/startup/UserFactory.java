package com.example.startup;

import com.example.user.Role;
import com.example.user.User;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import module java.base;

/**
 * シーダーが投入するUserエンティティを生成するファクトリ。
 */
@ApplicationScoped
public class UserFactory {

    /**
     * 初期投入用のUserエンティティを生成する。
     *
     * @param username    ユーザー名
     * @param email       メールアドレス
     * @param rawPassword 平文パスワード
     * @param role        ロール
     * @return 生成されたUserエンティティ
     */
    public User newUser(String username, String email, String rawPassword, Role role) {
        var now = Instant.now();
        var user = new User();
        user.username = username;
        user.email = email;
        user.passwordHash = BcryptUtil.bcryptHash(rawPassword);
        user.role = role;
        user.createdAt = now;
        user.modifiedAt = now;
        return user;
    }
}
