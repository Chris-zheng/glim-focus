package com.chaozheng.glim.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Apple
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * M1：Supabase 客户端单例（Auth + Postgrest）。
 * 深链：`glim://login-callback`（Google/Apple 浏览器 OAuth 完成后回跳 App，
 * 需在 Supabase Dashboard → Authentication → URL Configuration → Redirect URLs
 * 添加 `glim://login-callback`，并在 AndroidManifest / iOS Info.plist 注册 scheme）。
 */
object Supabase {
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SupabaseConfig.URL,
        supabaseKey = SupabaseConfig.ANON_KEY,
    ) {
        install(Auth) {
            scheme = "glim"
            host = "login-callback"
        }
        install(Postgrest)
    }
}

/** 认证仓库：邮箱 + Google/Apple 一键登录（浏览器 OAuth 流程） */
interface AuthRepository {
    /** 会话状态流（true = 已登录） */
    val sessionStatus: Flow<Boolean>

    suspend fun signUpWithEmail(email: String, password: String)

    suspend fun signInWithEmail(email: String, password: String)

    /** Google 一键登录（浏览器流程；服务端需配置 Google Web OAuth，见 SUPABASE-SETUP 附录 B） */
    suspend fun signInWithGoogle()

    /** Apple 一键登录（浏览器流程；服务端需配置 Apple Services ID，见 SUPABASE-SETUP 附录 A） */
    suspend fun signInWithApple()

    suspend fun signOut()

    suspend fun currentUserId(): String?

    suspend fun currentUserEmail(): String?
}

class SupabaseAuthRepository(
    private val client: SupabaseClient = Supabase.client,
) : AuthRepository {

    override val sessionStatus: Flow<Boolean> =
        client.auth.sessionStatus.map { it is SessionStatus.Authenticated }

    override suspend fun signUpWithEmail(email: String, password: String) {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signInWithEmail(email: String, password: String) {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun signInWithGoogle() {
        client.auth.signInWith(Google)
    }

    override suspend fun signInWithApple() {
        client.auth.signInWith(Apple)
    }

    override suspend fun signOut() = client.auth.signOut()

    override suspend fun currentUserId(): String? = client.auth.currentUserOrNull()?.id

    override suspend fun currentUserEmail(): String? = client.auth.currentUserOrNull()?.email
}
