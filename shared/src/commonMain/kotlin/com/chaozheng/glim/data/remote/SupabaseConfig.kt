package com.chaozheng.glim.data.remote

/**
 * Supabase 连接配置（M1）
 *
 * 填入方式：见 `backend/SUPABASE-SETUP.md`。
 * ⚠️ anon key 是客户端公开密钥（非机密），但正式发布建议改为构建期注入（Phase 3 处理）。
 */
object SupabaseConfig {
    const val URL = "https://YOUR_PROJECT_REF.supabase.co"
    const val ANON_KEY = "YOUR_SUPABASE_ANON_KEY"
}
