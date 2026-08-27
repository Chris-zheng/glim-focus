package com.chaozheng.glim.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** M1：Supabase 客户端单例（Auth + Postgrest）；配置见 SupabaseConfig */
object Supabase {
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = SupabaseConfig.URL,
        supabaseKey = SupabaseConfig.ANON_KEY,
    ) {
        install(Auth)
        install(Postgrest)
    }
}

/** 认证仓库：邮箱注册/登录、退出、会话状态流（Apple/Google 登录 Phase 1 后半接入） */
interface AuthRepository {
    /** 会话状态流（true = 已登录） */
    val sessionStatus: Flow<Boolean>

    suspend fun signUpWithEmail(email: String, password: String)

    suspend fun signInWithEmail(email: String, password: String)

    suspend fun signOut()

    suspend fun currentUserId(): String?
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

    override suspend fun signOut() = client.auth.signOut()

    override suspend fun currentUserId(): String? = client.auth.currentUserOrNull()?.id
}
