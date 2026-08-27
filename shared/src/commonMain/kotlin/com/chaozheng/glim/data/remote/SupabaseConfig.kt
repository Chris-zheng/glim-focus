package com.chaozheng.glim.data.remote

/**
 * Supabase 连接配置（M1）
 *
 * 填入方式：见 `backend/SUPABASE-SETUP.md`。
 *
 * ⚠️ ⚠️ 重要：必须使用 **legacy anon key**（旧版 anon public key，`eyJ...` 开头的 JWT），
 * **不要**使用新版 publishable key（`sb_publishable_...` 前缀）。
 * supabase-kt 3.8.0 将 supabaseKey 放入 `apikey` 请求头，期望的是 anon JWT 格式；
 * 使用新版 publishable key 会导致服务端返回 "JWT is invalid"。
 * （Dashboard 位置：Project Settings → API → 展开 "Legacy API keys" 区域 → anon public）
 *
 * ⚠️ anon key 是客户端公开密钥（非机密），但正式发布建议改为构建期注入（Phase 3 处理）。
 */
object SupabaseConfig {
    const val URL = "https://YOUR_PROJECT_REF.supabase.co"
    const val ANON_KEY = "YOUR_LEGACY_ANON_KEY"
}
