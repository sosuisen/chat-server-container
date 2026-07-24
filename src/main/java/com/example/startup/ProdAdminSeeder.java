package com.example.startup;

import com.example.user.Role;
import com.example.user.User;
import com.example.validator.ValidEmail;
import com.example.validator.ValidPassword;
import com.example.validator.ValidUsername;
import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import module java.base;

/**
 * prodプロファイル起動時に初期管理者を投入するシーダー。
 * ユーザーが0件の場合のみ実行する。
 */
@ApplicationScoped
@IfBuildProfile("prod")
public class ProdAdminSeeder {

    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;
    private final Validator validator;
    private final UserFactory userFactory;

    /**
     * {@code ProdAdminSeeder}を生成する。
     *
     * @param adminUsername 初期管理者ユーザー名
     * @param adminEmail    初期管理者メールアドレス
     * @param adminPassword 初期管理者パスワード
     * @param validator     初期管理者の設定値を検証するBean Validationバリデータ
     * @param userFactory   Userエンティティを生成するファクトリ
     * @throws NullPointerException     引数がnullの場合
     * @throws IllegalArgumentException ユーザー名・メールアドレス・パスワードのいずれかが未設定の場合
     */
    public ProdAdminSeeder(
            @ConfigProperty(name = "app.initial-admin.username") Optional<String> adminUsername,
            @ConfigProperty(name = "app.initial-admin.email") Optional<String> adminEmail,
            @ConfigProperty(name = "app.initial-admin.password") Optional<String> adminPassword,
            Validator validator,
            UserFactory userFactory) {
        Objects.requireNonNull(adminUsername, "adminUsername must not be null");
        Objects.requireNonNull(adminEmail, "adminEmail must not be null");
        Objects.requireNonNull(adminPassword, "adminPassword must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
        this.userFactory = Objects.requireNonNull(userFactory, "userFactory must not be null");

        var username = adminUsername.filter(value -> !value.isBlank()).orElse(null);
        if (username == null) {
            throw new IllegalArgumentException("app.initial-admin.username must be configured");
        }
        var email = adminEmail.filter(value -> !value.isBlank()).orElse(null);
        if (email == null) {
            throw new IllegalArgumentException("app.initial-admin.email must be configured");
        }
        var password = adminPassword.filter(value -> !value.isBlank()).orElse(null);
        if (password == null) {
            throw new IllegalArgumentException("app.initial-admin.password must be configured");
        }

        this.adminUsername = username;
        this.adminEmail = email;
        this.adminPassword = password;
    }

    /**
     * アプリケーション起動イベントを受け取り、初期管理者を投入する。
     *
     * @param event 起動イベント
     * @throws ConstraintViolationException 初期管理者の設定値が形式に違反している場合
     */
    @Transactional
    public void onStart(@Observes StartupEvent event) {
        if (!canSeed()) {
            return;
        }

        var config = new ProdAdminConfig(adminUsername, adminEmail, adminPassword);
        validate(config);
        persist(config);
    }

    boolean canSeed() {
        return User.count() == 0;
    }

    private void validate(ProdAdminConfig config) {
        var violations = validator.validate(config);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }

    void persist(ProdAdminConfig config) {
        var admin = userFactory.newUser(config.username(), config.email(), config.password(), Role.admin);
        admin.persist();
    }

    record ProdAdminConfig(
            @ValidUsername String username,
            @ValidEmail String email,
            @ValidPassword String password) {
    }
}
