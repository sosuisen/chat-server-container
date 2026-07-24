
package com.example.startup;

import com.example.user.Role;
import com.example.user.User;
import io.quarkus.arc.profile.IfBuildProfile;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import module java.base;

/**
 * dev・testプロファイル起動時に初期ユーザーを投入するシーダー。
 * ユーザーが0件の場合のみ実行する。
 */
@ApplicationScoped
@IfBuildProfile(anyOf = { "dev", "test" })
public class DevUserSeeder {

    private final UserFactory userFactory;

    /**
     * {@code DevUserSeeder}を生成する。
     *
     * @param userFactory Userエンティティを生成するファクトリ
     * @throws NullPointerException 引数がnullの場合
     */
    public DevUserSeeder(UserFactory userFactory) {
        this.userFactory = Objects.requireNonNull(userFactory, "userFactory must not be null");
    }

    /**
     * アプリケーション起動イベントを受け取り、開発用ユーザーを投入する。
     *
     * @param event 起動イベント
     */
    @Transactional
    public void onStart(@Observes StartupEvent event) {
        if (User.count() > 0) {
            return;
        }

        // あえてValidPasswordの通らないパスワードを設定しているため、
        // 本番環境でこの組み合わせのアカウントが存在することはない。
        // （ProdAdminSeederでは、ValidPasswordで検証している。）
        // .envへ隔離したほうがよいが、講義中のファイル配布の利便性のためハードコーディングしている。
        var admin = userFactory.newUser("admin", "admin@example.com", "pass", Role.admin);
        admin.persist();

        var alice = userFactory.newUser("alice", "alice@example.com", "pass", Role.user);
        alice.persist();
    }
}
