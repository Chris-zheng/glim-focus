# Glim Focus · Google Play 发布操作手册 v1

> **用途**：**每次发版**（v1.0.0 及之后所有版本）照此执行的操作手册。
> **首次发布**的账号要件、商店信息、分级/受众/数据安全表单填写见《Android 第一版发布指南 v1》。
> **本文档聚焦**：从代码冻结到生产发布的完整 SOP、可复用模板、排错与记录表。
> **包名**：`com.chaozheng.glim` ｜ **账号类型**：公司（Organization，豁免 12 人/14 天测试要求）

---

## 〇、一页速查（熟手直接看这里）

```bash
# 1. 冻结代码、确认测试通过
# 2. 递增版本号（androidApp/build.gradle.kts）
# 3. 构建签名 AAB（只在 Windows；动过资源名/格式就必须带 clean，见 §3.1）
gradlew.bat :shared:clean :androidApp:clean :androidApp:bundleRelease
# 4. 验证签名
jarsigner -verify androidApp/build/outputs/bundle/release/androidApp-release.aab
# 5. 上传: Play Console → Test and release → Production → Create new release
#    （若同一 AAB 已在 Internal 跑过 → 改用 Promote release，免重传）
# 6. 填 release notes（中/英，各 ≤500 字符）→ Next → Save
# 7. 分阶段发布百分比 → Review release → **Start rollout to Production** ★
# 8. 审核通过 → Publish（或 Managed publishing 手动放行）
# 9. 48h 内盯崩溃/ANR + PostHog 事件
```

> ★ **最容易漏的一步**：上传后必须 **Start rollout**。只上传 = Draft，用户看不到。

---

## 一、发版前检查清单（Pre-flight）

逐项打勾，任何一项不过就别发：

### 代码与质量
- [ ] 目标功能完成，相关测试通过（Mac 侧跑 iOS，Windows 侧编译验证）
- [ ] **Release 构建通过**（R8 minify + shrink 已开启）：`gradlew :androidApp:bundleRelease`
- [ ] 真机/模拟器冒烟：主链路（启动→专注→结算→日记/成就）+ 无崩溃
- [ ] `CHANGELOG.md` 更新本次变更

### 版本与数据（★ 最危险的两项）
- [ ] **versionCode 已递增**（Play 拒绝重复 code；见 §二）
- [ ] **versionName 已更新**（用户可见）
- [ ] **DB schema 若变更，迁移链已就绪**：
      `GlimDatabase.kt` 有对应 `MIGRATION_x_y`，且已在真机验证升级不丢数据
      （Release 构建**没有** destructive fallback —— 缺迁移会直接抛异常）
- [ ] 若改过 `cat_profile`/`focus_sessions` 等表，确认升级路径：装旧版→装新版→数据仍在

### 承诺一致性（合规，别自己打脸）
- [ ] 商店描述承诺仍成立（当前承诺：**不卖进度**、成长与收集只靠专注时间；v1.0 无内购）
- [ ] 若新增联网/收集行为 → 同步更新**隐私政策 + 数据安全表**（否则审核被拒）
- [ ] 新增皮肤/功能是否与描述数量一致（曾出现"十五款"vs 实际 14 款的错）

### 素材
- [ ] 截图反映当前真实界面（改版后需重拍）
- [ ] 特色图/图标在本次无变化（有变化才需换）

---

## 二、版本号策略

| 位置 | 字段 | 规则 |
| :--- | :--- | :--- |
| `androidApp/build.gradle.kts` | `versionCode` | **整数，每次上传必须比上次大**。永不复用、永不回退 |
| 同上 | `versionName` | 语义化，用户可见：`1.0.0` / `1.0.1` / `1.1.0` |

**命名约定**（建议）：
- `1.0.x` → 修 bug（hotfix / 维护版）
- `1.1.0` → 加功能（如 v1.1 的首个内购 / 氛围包；账号同步与声景在 v1.2）
- `2.0.0` → 大改版

**versionCode 分配表**（每次发版后补一行，避免冲突）：

| versionCode | versionName | 日期 | 轨道 | 内容 |
| :--- | :--- | :--- | :--- | :--- |
| 1 | 1.0 | 2026-09-09 | Internal testing | 首个内测包（含皮肤成年门禁 + 天使/凤凰可赚取） |
| 2 | 1.0 | 2026-09-11 | Internal testing | 中英文案订正（英文全量审校 + 中文 15 处）+ 分享出图（1080×1350 卡片）+ 评分引导（首封灯下信时请求一次） |
| 3 | 1.0 | 2026-09-11 | Internal testing | 分享埋点（share_opened/share_failed）+ 评分时机提前（≥3 次完成且跨 2 天）+ 商店名称/副标题/关键词换定位 + Play 首图改为「它记得」 |
| 4 | 1.0 | 2026-09-13 | Internal testing | 熄屏不算离开——去掉了专注期间的常亮，熄屏 / 锁屏不再判为离开（倒计时继续，到点按计划时长结算）；切走应用仍走 20 秒宽容。⚠️ **含回归：倒计时自然到点不结算**（#23 修复），不要推到 Production |
| 5 | 1.0 | 2026-09-14 | Internal testing | 自 code 4 起：倒计时到点结算修复（#23）+ D1–D7 每日节拍（开 D2 / D5 / D7，#27 / #28）+ 引导预告第一封信（#28）+ 节拍修复（D7 保证有信可看、D2 回声按实际时长且只复刻可选时长、D5 按猫咪档案的完成分钟、补生成的信跟随应用语言）。**code 5 已确认被 Play 用掉，不可再传** |
| 6 | 1.0 | 2026-09-18 | Internal testing | 与 code 5 内容相同，仅递增版本号（code 5 已在 Play 用掉）。含 #23 倒计时到点结算、#27/#28/#29 节拍、#33 提审前加固与审查修复 |
| 7 | 1.1 | 2026-10-21 | Internal testing（占号） | **v1.1 第一个包**：手账风 UI 改造（D0–D5）+ 邂逅 + 桌面小组件 + 减弱动态效果 / 超大字号退让。⚠️ 这个包的用途是**解锁 Play 的一次性商品创建**（manifest 已声明 `com.android.vending.BILLING`），**不要推到 Production**：此时 `PRO_ENABLED = false`，小组件会显示「解锁 Glim+ 后…」而 app 里没有购买入口 |
| 8 | 1.1 | 2026-10-22 | Internal testing | **v1.1 测试轨道第二个包**：含 RevenueCat 接入（T2）、PRO_ENABLED 打开、设置页商店诊断行。code 7 已在两端上传过，故从 8 起。⚠️ 仍不推 Production —— 要等《v1.1 沙盒验收清单》跑完，且 `STORE_DIAGNOSIS_ROW` 置回 false |
| 9 | 1.1 | 2026-11-01 | Internal testing（**已用掉，勿再传**） | **v1.1 测试轨道第三个包，也是沙盒验收真正要用的包**：激活漏斗 + 日记成册（`cat_diary.note`，**DB v8 → v9**）+ 分享模板 + UI v3（PR #95）＋**品牌改版（改名 + 新图标，与 v1.1 同包上）**。code 8 已在内测轨道用掉，故从 9 起。改名落在 `app_name`：`values/` 为 `微光猫`、`values-en/` 为 `Glim Focus`，装上去中文机显示中文名、英文机显示英文名。仍不推 Production。⚠️ **2026-11-11 实测报 `Version code 9 has already been used`** —— 这一行原先写「占号，未出包」，实际号已被用掉（谁传的、传到哪条轨道没记录），本表再次落后于 Play |
| 10 | 1.1 | 2026-11-11 | Internal testing（**待上传，内测用这个**） | **与 code 9 同一份代码**，仅递增版本号（code 9 已在 Play 用掉）：激活漏斗/日记成册（DB v8→v9）/分享模板/UI v3 + 小组件画猫与双语 + 时长档位与新图标 + `CFBundleLocalizations`（iOS 侧）。构建：`28,327,443` 字节、`versionName 1.1`、`jar verified.`，日志 `.tools/aab-build-v11-build10.log`。**iOS 侧同步升到 build 10**（9 未归档，跳过不浪费什么），两端同号便于对表。⚠️ **2026-11-29 已按修完 #111 的 main 重出同一号**（`28,328,212` 字节，日志 `.tools/aab-build-v11-build10-fix.log`）：code 10 从未上传过，重出不会撞号；~~上传请用 11-29 这个包~~ ⚠️ **2026-12-21 作废：这两个包都别传** |
| 11 | 1.1 | 2026-12-21 | Internal testing（**已出包，待上传**） | **内测真正要用的包**。✅ 2026-12-22 09:11 Windows clean 出包（`:androidApp:clean :androidApp:bundleRelease`，日志 `.tools/aab-build-v11-build11.log`）：**`40,896,061` 字节**、`versionCode 11` / `versionName 1.1`、`jar verified.`，签名证书 SHA-256 `6A:53:F7:4B:…:F4:56` 与 `keystore.properties` 指向上传密钥一致；包内 6 张 `room_*.webp`、无旧 `room_*.png` 残留。**待上传**。code 10 的两个 AAB（11-11、11-29）都在 #115 之前，装上去**没有房间、没有 20 款皮肤、没有声景** —— 内容变了就必须换号，况且本手册 2026-11-11 立的规矩是「写进表的号一律当作可能已用，下一版 +1」。内容：code 10 的全部 ＋ **#115 Phase 2A/2B**（6 层水彩房间引擎 + 6 套房间（4 套 Glim+）+ 皮肤 14→20 + 形态 4 天界神猫 + 100/365 天纪念日领结 + 前台双轨声景与微音效）。资源净增 73 个文件 / 10.0 MB 原始字节。**体积：约 40,875,649 字节**（较上一版 28,328,212 增 44%）—— 这是 2026-12-21 在 Mac 上出的**未签名**包实测值，签名只增几 KB，可作估计；**以 Windows 出的签名包为准，上传后回填确值**（Mac 那份已删，见《[双端测试包发布步骤](双端测试包发布步骤.md)》§2.0）。⚠️ 仍不推 Production |
| 12 | 1.1 | 2026-12-22 | **已作废，改用 code 13** | **code 11 作废，改用这一号。** 11 的包（12-22 Windows 出，40,896,061 字节）**从未上传**，但本表 2026-11-11 立的规矩是「只要一个号被写进本表，就当作可能已用，下一版一律 +1」—— code 5 和 code 9 都是栽在「表里写着没传、上传时报 already been used」。况且内容本来就变了：code 11 之后合入的四个修复都是**用户能直接看见**的缺陷，带着它们上线没有意义 —— **#121** 付费墙漏列房间与声景（比商店描述少卖两样）、**#123** 专注页十款整版画被当精灵抠，带白点毛边、花田是个矩形贴纸、**#124** 结算页画成月亮上的闭眼小猫（穿着皮肤也一样）、**#125** 小组件的猫被卡边切掉尾巴与前爪、英文日记截成半句。⚠️ 仍不推 Production —— 要等《v1.1 沙盒验收清单》跑完，且 `STORE_DIAGNOSIS_ROW` 置回 false | ⛔ **2026-12-23 作废**：这一号从 12-22 占到 12-23 始终「待出包」，**两端都没出过包、更没上传**，但期间 main 又合入了七个 PR（#129 付费墙审核截图、#130 解锁揭晓与削耳朵、#132 换装页独立、#133 五款意图皮肤进度条、#134 iPad 首页居中、#135 换装页宽屏排布）。按本表「只要一个号被写进本表，就当作可能已用，下一版一律 +1」的规矩递进到 13 —— 这条规矩是被 code 5 和 code 9 咬出来的，不为省一个号破例。
| 13 | 1.2 | 2026-12-23 | Internal testing（**已出包，但 versionName 已过期，需重出**） | ✅ 2026-12-24 11:17 Windows 出包（`:shared:clean :androidApp:clean :androidApp:bundleRelease`，日志 `.tools/aab-build-v11-build13.log`）：**`38,545,243` 字节 / 304 项**、`versionCode 13` / `versionName 1.1`、`jar verified.`；证书 SHA-256 仍是上传密钥 `6A:53:F7:4B:…:F4:56`。包内核对：drawable 101 个与源码一一对应，**无 #127 删掉的 19 张 `layer_*_focus.png`**（只 `:androidApp:clean` 时它们还在，包 40,913,079 字节 —— 见 §3.1）。⛔ **2026-12-24：这个包别传，要重出** —— iOS 侧 1.1 这条预发布线已过审关闭（ASC 把 1.1 (13) 的包退了，`Invalid Pre-Release Train`），两端 `versionName` 历来保持一致，故一起走到 **1.2**。11:17 那个包出在改版本号之前，里面还是 `versionName 1.1`。**`versionCode` 不必动**（13 从未上传过，重出不撞号），只需在改完版本号的 main 上重跑一次 `:shared:clean :androidApp:clean :androidApp:bundleRelease`；顺带确认包里带上了 #137（`STORE_DIAGNOSIS_ROW` 置回 false，09:32 合入）。 **内测真正要用的包。** 在 code 12 之上多出七项用户可见的改动：**#130** 解锁弹窗与成就图鉴**每一款皮肤的耳朵都被裁掉**（画框 0.733 配 Crop，原画 0.558，顶部各削 47dp / 13dp）；解锁揭晓从一个 420ms 的齐出 fade 拆成七拍。**#132** 皮肤从成就页（第 6 块、页顶往下约 1.2 屏）搬出来独立成**换装页**，入口挂在首页那行本就写着皮肤名的字上，**没有新增控件**；换装路径从五步变两步，且选了当场可见。**#133** 学习/阅读/编码/创作/冥想五款皮肤补上进度条（有进度条的条件 13 → 18 个）。**#134** iPad 首页底部整块原本钉在左边 54%（`readableWidth` 不自己居中）。**#135** 换装页在 iPad 上原本是九列小卡、底部空四成半。**#129** 重拍 ASC 内购审核截图（旧图少列两条权益、价格是手工占位的 ¥48、按钮是桩）。⚠️ 仍不推 Production —— 要等《v1.1 沙盒验收清单》跑完（`STORE_DIAGNOSIS_ROW` 已于 #137 置回 false） |
> ⚠️ **code 5 已确认被 Play 用掉** —— 2026-09 上传时报 `Version code 5 has already been used`。
> 本表此前把它记为「待上传」并写着「从未上传，号仍可用」，那是**错的**（表落后于 Play 所致）。
> 下一版从 **code 6** 起，code 5 永远不可再用。

> ⚠️ **code 9 同样如此（2026-11-11）** —— 本表记的是「占号，未出包」，上传时却报 `already been used`。
> 同一个坑踩了第二次：**表的"占号"不等于"没上传"**。规矩改成：只要一个号被写进本表，
> 就当作"可能已用"，下一版一律 +1，不再回头复用「占号但没出包」的号。

#### 版本号纪律（避免 “Version code N has already been used”）

**规则一句话**：versionCode 在这个应用内**永久唯一** —— 不分轨道、不分测试/正式，
**上传过一次就再也没有了**。删除 release、停掉 rollout、下架、被拒，都不会把号还给你。

所以同一个 code 只有两条合法路径：

| 你的目的 | 做法 | 为什么 |
| :--- | :--- | :--- |
| 把**已经传过**的包换到别的轨道（Internal → Production） | **Promote release** | 同一个 AAB、同一个 code，官方推荐路径，不需要重传 |
| 内容有任何改动（哪怕只改一行代码） | **递增 versionCode → 重新构建 → 上传** | 一个 code 不能对应两份不同的二进制，Play 会直接拒 |

**三个最容易踩的坑**：

1. **改了 `versionCode` 却没重新构建**，拖进去的还是上一次那个 .aab —— 报错依旧是「code 2 已用过」，
   看起来像 Play 在刁难，其实传的是旧文件。
2. **把同一份 AAB 再传一次**想换轨道 → 必然报错，正确做法是 Promote。
3. **表没跟上**：上传成功后忘了在本页补行，过几天就分不清哪些号已经用掉了
   （2026-09-11 就是这么撞上的：文档写着 code 2「待上传」，实际已经传上去了）。

**上传前 30 秒核对（三步，缺一不可）**：

```powershell
# 1. 源里的号
Select-String -Path androidApp/build.gradle.kts -Pattern "versionCode"
# 2. 手上这个 AAB 里真实的号（aapt2 读不了 AAB，只能用这个脚本）
python tools/check_aab_version.py androidApp/build/outputs/bundle/release/androidApp-release.aab
# 3. 这个号在上面的《分配表》里出现过没有 —— 出现过就是不能用
#    号从源里现取，**不要写死**：这里曾经写死过 "^\| 3 \|"，
#    等到 code 3 用掉之后，这条命令就开始误导人（照抄会去查一个早就用掉的号）。
$n = (Select-String -Path androidApp/build.gradle.kts -Pattern 'versionCode = (\d+)' |
      Select-Object -First 1).Matches[0].Groups[1].Value
Select-String -Path "docs/04-发布与运维/GooglePlay发布操作手册.md" -Pattern "^\| $n \|"
```

三处自洽 → 上传；任何一处对不上 → **不要传**，先改号重建。

**已经用掉的号去哪查**（Play 后台才是唯一权威）：
`Play Console → Test and release → App bundle explorer` 列出全部已上传过的 code，
`Internal testing / Production → Releases` 里是各轨道的 rollout 历史。
本页的两张表只是**备忘录**，和后台不一致时以后台为准，并回来把表改对。

> 测试用的旁路：Play 的**内部应用分享（Internal app sharing）**允许上传已经用过的 versionCode，
> 不占正式号。它适合「只想让测试者装一下最新包」，但**不能当发布路径**（不走审核、不下发到任何轨道）。

> **⚠️ versionCode 在整个应用内唯一**：任何**已上传过**的 code 都不能再次上传——**跨轨道也一样**。
> 所以「internal 传了 code 1，production 再传 code 1」会被拒（Version code 1 has already been used）。
>
> **两条正确路径**：
> 1. **Promote（推荐，测试过的包直接转正）**：
>    `Internal testing → Releases` → 找到已 rollout 的 release → **Promote release → Production**
>    —— 同一个 AAB（code 不变），无需重新上传，且是"测过的那一份"。
> 2. **重新构建**：把 `versionCode` 加到 2 → 重建 → 上传到 Production。
>
> 结论：**内部测试的产物可以直接 promote 到正式轨道**，这是官方推荐做法；
> 只有当你改动过代码才需要新 code。

---

## 三、构建与签名

### 3.1 构建（**只在 Windows 这台机器上**）

上传密钥（`.jks` + `keystore.properties`）只在这台机器。Mac 上构建的结果必然是**未签名、不可上传**的包，
且不能用新建 keystore 顶替（Play App Signing 会报 key mismatch，见 §十）。
机器分工与边界见《[双端测试包发布步骤](双端测试包发布步骤.md)》§2.0。

```bash
cd /d D:\MyProject\Glim
gradlew.bat :shared:clean :androidApp:clean :androidApp:bundleRelease
```
产物：
- AAB：`androidApp/build/outputs/bundle/release/androidApp-release.aab`
- APK（自测用）：`androidApp/build/outputs/apk/release/androidApp-release.apk`

> ⚠️ **`clean` 不是可选的 —— 只要这一轮动过 `composeResources/` 下文件的名字或扩展名**（删除、改名、换格式都算）。
>
> `copyAndroidMainComposeResourcesToAndroidAssets` **只复制、不删除**：2026-12-21 实测中，
> #118 删掉的 6 张 `room_*.png` 仍留在 `shared/build/generated/assets/` 里被打进 AAB，
> 同一个包里同时装着 `room_sunlit_day.png` 和 `room_sunlit_day.webp`，白白多了 2,060,949 字节。
> **不报错、不告警、也不会显示错图**（生成的访问器只指向 `.webp`），只能靠列包内文件或比体积发现。
> 只改图片内容、不动文件名可以不 clean；拿不准就 clean。
>
> ⚠️⚠️ **`:androidApp:clean` 清不掉这些 —— 必须连 `:shared:clean` 一起**（2026-12-24 实测）。
>
> 旧副本在 `shared/build/generated/assets/`，是 **shared 模块**的产物，`androidApp:clean` 根本不碰它。
> 12-24 出 build 13 时只带了 `:androidApp:clean`：`bundleRelease` 成功，包却是 **40,913,079 字节 / 323 项** ——
> #127 删掉的 19 张 `layer_*_focus.png`（原始 2,361,847 字节）原样躺在包里。补上 `:shared:clean` 重出
> 才对：**38,545,243 字节 / 304 项**，包内 drawable 101 个与源码 101 个一一对应。
> 12-21 那次只 `:androidApp:clean` 看起来解决了，是因为之前有人做过全量 clean —— 别把巧合当结论。

### 3.2 验证签名（每次上传前做，30 秒）
```bash
jarsigner -verify androidApp/build/outputs/bundle/release/androidApp-release.aab
# 期望输出: jar verified.
```
或用 apksigner 看证书指纹核对（应与 .jks 一致）：
```bash
apksigner verify --print-certs androidApp/build/outputs/apk/release/androidApp-release.apk
```

### 3.3 密钥安全（红线）
- 上传密钥：`keys/android/glim-upload.jks`（**已离线备份**，丢失=无法更新应用）
- 签名配置：`keystore.properties`（已 gitignore，**绝不入库**）
- 备份内容：.jks + 密码 + alias + 指纹（`keys/android/README-KEY-BACKUP.txt`）
- 若在 CI/他人机器构建：需自行放入 keystore.properties（未配置时产物为未签名）

### 3.4 Play App Signing（推荐保持开启）
Google 保管签名密钥，你只保管上传密钥。首次上传时已选 "Let Google manage..." 即生效。
> 好处：上传密钥万一泄露/丢失，可申请 Play 重置，不必换应用。

---

## 四、上传到 Production（详细步骤）

### 4.0 先判断：重新上传，还是 Promote？

| 你的情况 | 做法 |
| :--- | :--- |
| 该 AAB **已在 Internal/Closed testing 跑过**且代码未变 | **Promote release**（§4.0a）——官方推荐，免重传 |
| 代码有改动 / 从未上传过 | 递增 versionCode → 重新构建上传（§4.1 起） |

#### 4.0a Promote（把测过的包转正）
**Internal testing → Releases 标签** → 在已 rollout 的 release 行点 **Promote release** →
选 **Production** → 确认 versionCode/versionName → 填 release notes →
**Review release → Start rollout to Production**

> 好处：发出去的正是测试者验证过的同一份二进制，不存在"测的和发的不是一个包"的风险。

### 4.1 进入（重新上传路径）
**Play Console → Test and release → Production → Releases 标签 → Create new release**

> 首次发布前需 `Dashboard` 所有 "Set up your app" 任务为绿（App content / Store listing /
> Countries & regions）。组织账号**不需要** production access 申请。

### 4.2 上传 AAB
1. **App bundle** → Upload → 选 `androidApp-release.aab`
2. 确认出现 **"Your app bundle is signed with the correct key"**
   - 若提示 key mismatch → **立刻停止**，核对 `keystore.properties` 指向的 .jks 是否正确
3. Play 自动带出 versionCode/versionName —— **核对是否为目标值**

### 4.3 Release name 与 notes
- **Release name**：与 versionName 一致（如 `1.0.1`）
- **Release notes**（按语言分别填，Play 会依用户语言显示）：

**中文（zh-CN）模板**
```
· 修复了 xxx
· 优化了 xxx
```
**English（en-US）模板**
```
- Fixed xxx
- Improved xxx
```
> 语气沿用产品基线：陈述、不评价、不催促。首版示例：
> zh「第一版。一只住在你手机里的猫，陪你专注。」/ en「First release. A cat that lives in your phone, keeping you company while you focus.」

### 4.4 分阶段发布（Staged rollout）
Production 支持按比例放量，建议：

| 阶段 | 比例 | 观察时长 | 通过条件 |
| :--- | :--- | :--- | :--- |
| 1 | **20%** | 24h | 崩溃率 < 1%、无 P0、评分无异常 |
| 2 | **50%** | 24h | 同上 |
| 3 | **100%** | — | 全量 |

- 遇问题：**Halt rollout**（暂停放量，已装用户不受影响）→ 修复 → 传新版本
- ⚠️ 不能"回滚到旧版本"——只能暂停 + 发新版本修复

### 4.5 ★ 发布（Rollout）
1. **Next** → **Save**（此时是 Draft）
2. 回 Releases 页 → Draft 行 → **Review release** → 检查警告
3. **Start rollout to Production** → 确认
4. 状态变 **Available**（Managed publishing 开启时需再手动 Publish）

### 4.6 Managed publishing（可选）
开启后审核通过不会自动上线，由你在合适时机点 Publish（便于配合 iOS 同日上架）。

---

## 五、审核

| 项 | 说明 |
| :--- | :--- |
| 首次审核 | 1-3 天（新组织账号可能更久，预留 1 周） |
| 后续版本 | 通常数小时 - 1 天 |
| 审核中改动 | 不可修改本次上传的 AAB；要改需上传新 versionCode |

**本应用常见风险点与预防**：
| 风险 | 预防 |
| :--- | :--- |
| 数据安全表与隐私政策不一致 | 任何新增联网/收集都同步两处 |
| 描述夸大（数量/功能对不上） | 发版前核对描述里的数字与真实一致 |
| 截图与真实界面不符 | 界面改动后重拍截图 |
| 无登录凭据被问 | 审核备注已说明"无需账号，全部功能首启可用" |
| 权限说明 | 当前仅 INTERNET + POST_NOTIFICATIONS（提醒），用途清晰 |
| 评分弹窗「看不到」误判为 bug | 正常路径：只有 Play 安装才弹 + Play 自带配额；侧载包不消耗那次机会（说明见下方） |

**评分引导（Android）** —— 三条要知道的事实：

1. **只有从 Play 装的应用才会弹**。`adb install` 的包调用 `requestReviewFlow` 一定静默无操作，
   和「功能坏了」的现象完全一样。
2. **app 侧加了「安装来源必须是 Play」的判断**（`AppReview.android.kt` 的 `appReviewPossible()`）：
   侧载包**不会**消耗「一生一次」的机会，等真的从 Play 装上正式版仍能弹。
   没有这道闸，我们自己的测试机就会把机会烧掉且毫无提示。
3. **触发时机是「打开猫咪日记且已有灯下信」**。第一封信在**次周**才生成（当周有专注记录即可），
   所以最快也要第 7 天左右才可能看到 —— 这是刻意的（好感最高的一刻，且一周只有一次）。
   测试时不要用 `pm clear` 之外的方式反复试，机会只有一次。

**被拒后流程**：按拒信修 → 递增 versionCode → 重新上传 → Start rollout（同一轨道）。

---

## 六、发布后 48 小时

- [ ] **崩溃监控**：Play Console → Quality → **Crashes & ANRs**（首日必看）
- [ ] **ANR**：同上标签页；本应用无重后台任务，正常应接近 0
- [ ] **PostHog**：确认 `app_launch` / `focus_complete` 有新版本事件（SDK 联网正常）
- [ ] **商店页**：截图/描述/图标在真实商店页渲染正常
- [ ] **评分与评论**：及时回复（尤其 Bug 反馈）
- [ ] **留存基线**：记录 D1 激活数（长期对比用）

**分级响应**：
| 级别 | 现象 | 动作 |
| :--- | :--- | :--- |
| P0 | 崩溃率 > 2% / 主链路不可用 | Halt rollout + 立即热修 |
| P1 | 局部功能异常 | 暂停放量，评估是否热修 |
| P2 | 文案/UI 小问题 | 记录，下次版本修 |

---

## 七、热修（Hotfix）流程

用于线上 P0/P1：

1. 从 `main` 拉修分支 → 只改必要代码（**不夹带新功能**）
2. 本地冒烟 + Release 构建验证
3. 递增 `versionCode`（如 2 → 3），`versionName` 加补丁号（1.0.0 → 1.0.1）
4. `gradlew :androidApp:bundleRelease` → 上传 → **Start rollout**（可先从 20% 起）
5. 审核通常数小时；通过后立即放量
6. 合并回 `main` + 更新 CHANGELOG

> 热修原则：小、快、可验证。别在热修里顺手重构。

---

## 八、每次发版 SOP（照着走）

```
□ 1  功能完成 + 测试通过
□ 2  更新 CHANGELOG.md
□ 3  ★ 先在 §二 分配表「占号」——写下将要使用的 versionCode，状态标为
     「已占用 · 待上传」；然后才改 androidApp/build.gradle.kts 的 versionCode / versionName
□ 4  若有 DB 变更 → 确认迁移链 + 真机升级验证
□ 5  核对商店描述承诺与真实一致（数字/功能/隐私）
□ 6  gradlew.bat :shared:clean :androidApp:clean :androidApp:bundleRelease（**在 Windows**；clean 的理由见 §3.1）
□ 7  jarsigner -verify 验证签名
□ 8  上传 AAB → 核对 versionCode + 密钥匹配
□ 9  填 release notes（中/英）
□ 10 分阶段 20% → Review → **Start rollout**
□ 11 审核通过 → Publish（如需配合 iOS 同日则用 Managed publishing）
□ 12 48h 崩溃/ANR/PostHog 观察
□ 13 放量 50% → 100%
□ 14 回填实际结果：§二 该行状态（已上传 / 被拒 / 撤销）+ §九 发版记录
```

> **为什么步骤 3 必须在构建前占号**：versionCode 永久唯一、跨轨道同样是"用过就没"，
> 而「Version code N has already been used」是**只能靠递增重建来补救**的社会性损失——
> 每次撞号都要多构建一份、多传一次、多改一次表。
>
> 这份表**已经连续两次因为落后于 Play 而造成同一个问题（code 2、code 5）**。
> 根因不是记不住，而是**写入时机**：原 SOP 把记录放在最后一步（步骤 14「补记」），
> 一旦上传后紧接着忙别的事，表就永久落后一格，而下一版会照着它选中已被用掉的号。
>
> 所以顺序改为「**先占号 → 再构建 → 上传 → 回填结果**」：占号是发版的**前置动作**，
> 不是收尾动作。表与 Play 不一致时**一律以 Play Console → App bundle explorer 为准**，
> 并当场回来把表改对。

---

## 九、发版记录表（每次填写）

| # | 日期 | versionName | versionCode | 轨道 | rollout | 审核结果 | 发布后问题 | 备注 |
| :-- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | 2026-09-09 | 1.0 | 1 | Internal testing | 1 人测试组 | 免审 | — | 首个内测包 |
| 2 | 2026-09-11 | 1.0 | 2 | Internal testing | 已上传 | 免审 | — | 文案订正 + 分享出图 + 评分引导（号已用掉，**不可再传**） |
| 3 | 2026-09-11 | 1.0 | 3 | Internal testing | 已上传 | 免审 | — | 分享埋点 + 评分时机提前 + 商店文案换定位 + 首图换「它记得」（号已用掉，**不可再传**） |
| 4 | 2026-09-13 | 1.0 | 4 | Internal testing | 已上传 | 免审 | ⚠️ 倒计时自然到点不结算（#21 回归） | 熄屏不算离开（焦点：不再常亮，锁屏不判离开）。**不要推到 Production**，由 code 5 取代（号已用掉，**不可再传**） |
| 5 | 2026-09-14 | 1.0 | 5 | Internal testing | **已上传** | 免审 | — | 倒计时到点结算（#23）+ D1–D7 节拍 D2 / D5 / D7（#27 / #28）+ 节拍修复。**code 5 已确认被 Play 用掉**（上传时报 `Version code 5 has already been used`），**不可再传** |
| 6 | 2026-09-18 | 1.0 | 6 | Internal testing | 待上传 | 待上传 | — | 版本号递增（code 5 已用掉）；内容同 code 5 |

---

## 十、排错速查

| 现象 | 原因 | 处理 |
| :--- | :--- | :--- |
| Play 报 "Version code X has already been used" | versionCode 未递增 | 改大后重建重建包上传 |
| 上传提示 key mismatch | 用了别的 .jks 签名 | 核对 keystore.properties，用同一密钥重建。**不要为了在 Mac 上出包而新建 keystore** —— 结果就是这一行 |
| `jarsigner -verify` 报 `jar is unsigned`，但 Gradle 显示 BUILD SUCCESSFUL | 这台机器没有 `keystore.properties`，release 签名配置压根没注册（`androidApp/build.gradle.kts:49-51`） | 换到有密钥的 Windows 机器重出（§3.1）。构建成功≠包可用，§3.2 是唯一拦截点 |
| AAB 比预期大 1~3 MB，包内同一张图有两种扩展名（或出现**源码里已删除**的图） | 改过资源文件名/格式却没 `clean`，或**只清了 androidApp**（旧副本在 `shared/build/generated/`） | `:shared:clean :androidApp:clean :androidApp:bundleRelease` 重出（§3.1）。无报错、无告警、不显示错图，只能靠列包内文件或比体积发现 |
| Start rollout 灰掉 | Dashboard 必填项未完成 | 补齐 App content / Store listing / Countries |
| 用户看不到新版本 | rollout 是 Draft / 未 Publish | 检查状态是否 Available |
| 审核被拒"数据安全不一致" | 申报与实际不符 | 按实际更新 Data safety + 隐私政策后重传 |
| 升级后用户数据丢失 | DB 迁移缺失 | 立即热修补 MIGRATION；Release 无 fallback 会崩而非静默清库 |
| 崩溃栈不可读 | R8 混淆 | Play 自动用 mapping 反混淆；本地用 `mapping.txt` |
| Play 提示未上传 native symbols | 无自有 NDK 代码 | **可忽略**（详见发布指南） |

---

## 十一、参考

- 首次发布要件（账号/商店信息/分级/受众/数据安全）：《Android 第一版发布指南 v1》
- 内部测试分发（opt-in 链接/测试者侧步骤）：同上 §六
- 密钥备份：`keys/android/README-KEY-BACKUP.txt`
- 商店文案终稿：《提审文案（App Store 与 Google Play）v1》
- 测试要求与账号类型（12/14 规则仅限个人账号）：上述指南"六·前置"
