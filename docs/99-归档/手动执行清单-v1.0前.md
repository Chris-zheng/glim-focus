# Glim Focus · 手动执行清单（v1.0 前，需你操作/外部资源）

> **版本**：v1.0 ｜ **日期**：2026-08-27  
> **⚠️ 2026-08-28 更新**：本清单部分条目已因 `FeatureFlags`（ACCOUNTS_ENABLED/PRO_ENABLED=false）**降级到 v1.1**——Supabase 配置（§二-8）、RevenueCat（§二-6）不再阻塞 v1.0 发布。  
> **权威清单已更新为《Glim Focus · 正式发布检查清单（Release Checklist）v1》，请以该文档为准。**  
> **说明**：今晚已执行 v0.3 + v1.0 中所有**不依赖外部资源**的开发项（见《未来开发计划》完成清单）。以下条目需要你手动获取资源或配置账号，完成后交回开发侧接入。按优先级排序。

---

## 一、图像资源（放入对应目录后告诉我，我来接线）

### 1. 猫咪姿态包（P0 · v0.3 回流核心）★ 最优先
- 用途：等待/想念回流（D2）、点击互动（呼噜/眯眼）
- 规格：与现有形态图一致 **1143×2048 JPG**，竖版，同光源/同笔触（Lo-Fi 动漫 × 水彩）
- 必须**参照现有 `cat_form_1.jpg` 保证同一只猫**（换姿态不换猫）
- 清单：
  - `pose_back.jpg` 背对姿态（等待想念：背对镜头，头微微回望）
  - `pose_back_rear.jpg` 回望姿态（可选，或合并为一张）
  - `pose_squint.jpg` 眯眼姿态（点击互动：满足/呼噜）
- 放置：`shared/src/commonMain/composeResources/drawable/`

### 2. 首日留痕插画版（P1 · 可选升级）
- 用途：首页角落"它还记得昨天"小物件（当前已用程序矢量兜底，插画版更精致）
- 规格：透明底 PNG，≤512×512，暖色水彩风，与首页同风格
- 清单（3 张）：`prop_book.png`（书）· `prop_cup.png`（咖啡杯）· `prop_cushion.png`（睡垫）

### 3. 意图成就皮肤 6 款（P0 · v1.0 皮肤体系）★ 大资产
- 用途：学霸猫/大师猫/书卷猫/极客猫/灵感猫/禅猫（方案见《皮肤图鉴》§六-B）
- 规格：6 款 × 2 形态（常态 + `-focus`）= **12 张**整幅插画 1143×2048
- prompt 模板见《美工需求清单与生产方式评估》§四（含学霸猫完整样例）
- 命名建议：`50-scholar.jpg / 50-scholar-focus.jpg` 等
- 放置：`artwork/`（走现有素材管线压缩后接入）

### 4. 数字字体（P1）
- 用途：计时页大数字"钟表仪式感"（当前用霞鹜文楷数字，可用；升级可选）
- 获取：任意 **OFL 开源**等宽衬线字体 TTF，推荐：
  - **Fraunces**（https://github.com/undercasetype/Fraunces，variable 版）
  - **Instrument Serif**（https://github.com/nicksimson/InstrumentSerif）
  - 或 **LXGW WenKai Mono**（文楷等宽版，风格最贴合现有字体）
- 放置：`shared/src/commonMain/composeResources/font/`（告诉我文件名即可）

### 5. 声景音效（P2）
- 用途：形态专属声景（雾/铃/风铃，Pro）
- 获取：免费可商用音效（如 freesound CC0、pixabay），短循环 5~10s
- 放置：暂存 `artwork/audio/` 或告知来源

---

## 二、账号与配置（V1.0 正式版必须）

### 6. 订阅服务 RevenueCat（P0 · Pro 付费核心）
- 注册 RevenueCat 账号（免费档足够）
- 配置两个平台：**Google Play（Play Billing）** + **App Store（StoreKit 2）**
- 创建产品：`glim_pro_monthly`（$2.99/月）、`glim_pro_yearly`（$12.99/年）、`glim_pro_lifetime`（$25.99 终身）+ 7 天试用（在商店后台配）
- 拿到 **Android + iOS 两套 API key** 给我 → 我接入 `ProService` 真实订阅（替换当前本地试用期逻辑）

### 7. 商店后台（发布前置）
- Google Play Console：创建应用（包名 `com.chaozheng.glim`）
- App Store Connect：创建应用（Bundle ID `com.chaozheng.glim`）
- 商店素材：logo-5 图标（已生成）、截图（可后续补）
- 这两项不阻塞开发，只阻塞发布

### 8. Supabase 配置（合并测试轮前置，未变）
- legacy anon key、Email Provider、Redirect URL 加 `glim://login-callback`、Apple/Google 附录 A/B（详见 `backend/SUPABASE-SETUP.md`）

---

## 三、Mac 侧（iOS 验证）

### 9. iOS 构建验证（P0）
- 在 Mac 上构建 iosApp，验证：Room @ConstructedBy、DisplayMode.ios、PlatformPrefs.ios、BuildInfo.ios、深链、**Share.ios / Reminder.ios 编译**（我写的 iOS actual 未经编译验证）
- 特别注意 `Reminder.ios.kt`（UNUserNotificationCenter API 签名）和 `Share.ios.kt`（UIActivityViewController）若报错，把错误发我修

---

## 四、建议执行顺序（明天）

1. **猫咪姿态包**（生图 3 张）→ 给我 → 我接入回流视觉
2. **RevenueCat 账号**（注册 + 拿 key）→ 给我 → 我接 IAP
3. **iOS Mac 构建验证**（先跑通再说）
4. 意图成就皮肤生图（量大，可分批）
5. 其余（字体/声景/留痕插画）随缘补

> 每完成一项，把文件路径或 key 发到会话，我立即接线并编译验证。
