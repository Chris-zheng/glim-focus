# ============================================================
# Glim Focus · Release 混淆规则
#
# 开启 minify 的收益是去掉未使用代码并缩小包体；风险是运行时才暴露的
# NoSuchMethod/ClassNotFound。以下规则针对本项目实际用到的反射型框架，
# 每条都注明了原因 —— 不要在不清楚原因的情况下删减。
# ============================================================

# ── Room ──
# Room 生成的 _Impl 类由运行时按名查找；实体与 DAO 也依赖字段名做列映射。
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-dontwarn androidx.room.paging.**

# ── Kotlinx Serialization（Supabase 依赖链使用）──
# 序列化器是伴生对象，按名解析；混淆后会 SerializationException。
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.chaozheng.glim.**$$serializer { *; }
-keepclassmembers class com.chaozheng.glim.** {
    *** Companion;
}

# ── Compose ──
# Compose 编译器插件生成的类不应被重命名破坏。
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# ── Ktor（Supabase 网络层，v1.0 未启用但仍在依赖树中）──
-dontwarn io.ktor.**
-keep class io.ktor.client.engine.okhttp.** { *; }

# ── Koin ──
# 依赖注入按类型解析，保留构造器签名。
-keepclassmembers class * {
    public <init>(...);
}
-dontwarn org.koin.**

# ── 数据实体 ──
# 导出功能按字段名生成 CSV/JSON 表头，混淆字段名会让导出文件失去可读性。
-keep class com.chaozheng.glim.model.** { *; }

# ── 保留行号，便于崩溃栈定位 ──
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
