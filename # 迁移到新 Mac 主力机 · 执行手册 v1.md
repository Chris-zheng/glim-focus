# 迁移到新 Mac 主力机 · 执行手册 v1

> 2026-09-12 · 覆盖 Glim Focus 与 Plume 两个项目，以及 MacBook Air (M3/16G/228G) 的后续定位。
> 现状基线：Air 数据卷 **186G/228G 已用，仅剩 3.6G（99%）**。四个主仓库全部 clean 且已推送。

---

## 〇、先定时机：现在就迁，别等提审开始

Glim 首发的唯一真阻塞是 **P-1「Apple 开发者账号公司迁移」**（见《首发日程表 v1》），目标窗口 2026-11 中旬。这件事决定了换机窗口：

- 账号公司迁移完成后 Team ID 会变，**现有证书与 profile 全部要重建**。本机现在只有一个 `Apple Development: Chao Zheng (5PJ2CS8276)`，**没有 Distribution 证书**。
- 所以：**现在换机 = 签名只需在新机从零建一次**。等 P-1 完成后再换机 = 在 Air 上建一套提审、再在 Pro 上建第二套，且发版机器在流程中途切换，风险最大。
- D0 由「审核通过那一刻」决定，不由你挑。**换机绝不能落在提审到发布之间。**

> **红线：P-1 完成、第一个 Distribution 证书签出之后，直到 D+7，不要换机。**
> 从今天到 11 月中旬有约两个月缓冲，现在动手时间充裕。

---

## 一、迁移资产分四类

| 类 | 内容 | 机制 |
| :-- | :--- | :--- |
| A | 四个主仓库的代码与历史 | `git clone`，零风险 |
| B | **git 忽略但不可重建的资产** | 手工搬，**本次最高风险** |
| C | 凭证与本机配置 | 迁移助手 + 手工 |
| D | 只存在于本机的孤儿项目 | 先建仓库再迁 |

### A. 四个主仓库（已全部 clean，0 未推送）

| 仓库 | 远程 | 分支 |
| :--- | :--- | :--- |
| Glim | `Chris-zheng/glim-focus` | `docs/launch-schedule` |
| Plume（文档工作区） | `Chris-zheng/plume-docs` | `main` |
| Plume/app-dev | `Chris-zheng/plume-rn` | `feature/v1.3` |
| Plume/plume-site | `Chris-zheng/plume-site` | `main` |

**Plume 是三仓库套娃。** `~/Developer/Plume/.gitignore` 明确忽略 `app-dev/` 与 `plume-site/`——它们是独立仓库。只 clone `plume-docs` 会得到一个只有文档的空壳，**而且不会有任何报错**。

代码总计 6.0G，其中约 4.5G 是 `shared/build`(1.1G)、`node_modules`(522M+371M)、`ios/Pods`、`dist`、`.gradle` 这类重建即得的产物——**不要用外接盘整目录拷**。

### B. git 忽略但不可重建 ← 优先级最高

| 路径 | 大小 | 为什么不能丢 |
| :--- | :--- | :--- |
| `Glim/artwork/store/composed/` | 58M | **已合成好的 App Store / Play 商店截图**，zh+en × iPhone65/69 + iPad13，首发提审直接要用 |
| `Glim/artwork/store/raw/` | 117M | 上面那些图的原始素材，重新合成必须有它 |
| `plume-site/public/audio-packs/` | ~285M | Plume 的音频包，产品核心资产 |
| `Plume/docs/release/1.4.0/store-assets/*.mov` | — | 商店演示屏录 |
| `Glim/local.properties` | 1 行 | `sdk.dir=...`，新机重建即可 |
| `Plume/app-dev/.env` | — | 有 `.env.example` 对照，但**实际值只在本机** |
| `plume-site/.env` | — | **无 example 兜底，风险更高** |
| `app-dev/ios/.xcode.env.local` | — | Pod 重装会重生成 |
| `~/Library/Developer/Xcode/Archives/` | 453M | 含 **dSYM**，首发后符号化崩溃报告必需 |

`artwork/store/` 虽然有 `compose_store_images.py` 可重新合成，但需要 raw 素材 + `seed_demo_data.py` 灌演示数据 + 重新截模拟器图。**首发在即，不要给自己留这个重做量。**

### C. 凭证与本机配置

- `~/.ssh/id_ed25519`（GitHub 用，四个仓库都是 SSH 远程）
- 钥匙串里的签名私钥 + `~/Library/Developer/Xcode/UserData/Provisioning Profiles/`（6 个）
- **`~/.claude/projects/`**——见下方第二节，有坑
- `~/.gitconfig`（`Chris-zheng` / `oahcchao@gmail.com`）
- `gh` **当前未登录**，新机装完要 `gh auth login`

### D. 孤儿项目：2.3G，只存在于这台 Air

```
~/apps/logic-living    1.3G  git 仓库，无 remote
~/apps/quant-app       540M  git 仓库，无 remote
~/apps/hanyu           302M  非 git
~/apps/Foxcub          171M  非 git
~/apps/spelling-game   140K  非 git
```

**抹盘就没了。** 迁移前第一件事应该是给它们建私有仓库推上去，而不是最后想起来。

> ⚠️ `~/Developer/Concentrate-Cat`（224M，git 但无 remote，含 69 个未跟踪文件如 `APP-STORE-METADATA.md`、`ART-BRIEF-PHASE-3.md`）**已从磁盘消失，废纸篓为空**。
> 如果是为腾空间删的，**先确认它已经推到远程或在 Time Machine 里**，再继续往下做。

---

## 二、Claude 的记忆按绝对路径做 key

`~/.claude/projects/` 下的目录名是路径编码的：`-Users-chaoz-Developer-Glim`、`-Users-chaoz-Developer-Plume`。

新机如果用户名不叫 `chaoz`，或项目放到 `~/Projects/` 而不是 `~/Developer/`，项目记忆（「双机分工」「v1.0 范围决定」这些）和全部会话历史会断链——**表现为失忆，但不会报错**。

> **新机用户名必须仍是 `chaoz`，项目路径必须仍是 `~/Developer/Glim` 和 `~/Developer/Plume`。** 这一条比什么都省事。

`~/.claude` 总共 480M，但绝大部分是 telemetry 和 backups，不用带。另外 `~/.claude/projects/` 里有个 `-Users-chaoz-Documents-Plume-app-dev` 是 Plume 还在 `~/Documents` 时代的残留，新机不用带。

---

## 三、迁移方式：迁移助手只迁用户账户

**不要整盘迁移。** 这块盘 99% 满，整盘搬会把 Xcode 缓存、旧 SDK、从未启动过的 Parallels 数据原样搬到新机；Homebrew 与 Xcode 的状态跨机复制也常留下半死不活的问题。

推荐混合：

1. **迁移助手只勾「用户账户」**——拿到钥匙串、`~/.ssh`、系统设置、App 授权、`~/.claude`
2. **开发工具链在新机全部重装**，不要迁

```bash
brew install bash cocoapods ffmpeg gh gogcli node ripgrep
```

```bash
brew install --cask android-commandlinetools temurin@21 temurin@25 jordanbaird-ice
```

Xcode 从 App Store 重装（当前 26.6），Android SDK 让 Android Studio 自己下（857M，不值得搬）。

> ⚠️ **JDK 版本漂移**：本机同时有 JDK 25（当前 `java -version` 生效）和 temurin@21。Glim 是 Gradle 项目，新机上 JDK 顺序不同很可能导致构建行为不一致——这正是「CI 是唯一防构建漂移的地方」要防的事。**新机第一次 Glim 构建成功后立刻与 CI 产物比一次，别等发版前。**

---

## 四、执行步骤

### 第一阶段 · 在 Air 上（抹盘前）

1. **确认 Concentrate-Cat 的下落**——已推远程？在 Time Machine 里？还是真丢了
2. **给 `~/apps` 的五个项目建私有仓库并推送**（logic-living、quant-app、hanyu、Foxcub、spelling-game）
3. **打包 B 类不可重建资产**到外接盘或云盘：

```bash
mkdir -p ~/Desktop/migrate && tar -czf ~/Desktop/migrate/glim-store-assets.tgz -C ~/Developer/Glim artwork/store && tar -czf ~/Desktop/migrate/plume-audio-packs.tgz -C ~/Developer/Plume/plume-site public/audio-packs && tar -czf ~/Desktop/migrate/xcode-archives.tgz -C ~/Library/Developer/Xcode Archives && ls -lh ~/Desktop/migrate/
```

> 盘只剩 3.6G，打包前先做第六节的「立即清理」腾出空间。

4. **把三个 `.env` 的实际内容抄进密码管理器**（`app-dev/.env`、`plume-site/.env`、以及 `app-dev/ios/.xcode.env.local` 的内容）
5. 确认四个仓库 `git push` 干净（现在已经是）
6. **Time Machine 做一次完整备份，保留到新机跑通发版流程之后再抹**

### 第二阶段 · 在 Pro 上

7. 初始化时**用户名设为 `chaoz`**
8. 迁移助手迁用户账户 → 验证：

```bash
ssh -T git@github.com
```

9. 装 Homebrew + 第三节那两条 brew 命令 + Xcode + Android Studio
10. **还原仓库结构**（注意 Plume 的套娃顺序）：

```bash
mkdir -p ~/Developer && git clone git@github.com:Chris-zheng/glim-focus.git ~/Developer/Glim && git clone git@github.com:Chris-zheng/plume-docs.git ~/Developer/Plume && git clone git@github.com:Chris-zheng/plume-rn.git ~/Developer/Plume/app-dev && git clone git@github.com:Chris-zheng/plume-site.git ~/Developer/Plume/plume-site && git -C ~/Developer/Plume/app-dev checkout feature/v1.3
```

11. **回填 B 类资产**：

```bash
tar -xzf ~/Desktop/migrate/glim-store-assets.tgz -C ~/Developer/Glim && tar -xzf ~/Desktop/migrate/plume-audio-packs.tgz -C ~/Developer/Plume/plume-site && tar -xzf ~/Desktop/migrate/xcode-archives.tgz -C ~/Library/Developer/Xcode
```

12. 回填 `.env` 三件套，并重建 `local.properties`：

```bash
echo "sdk.dir=$HOME/Library/Android/sdk" > ~/Developer/Glim/local.properties
```

13. `gh auth login`
14. Xcode 登 Apple ID → 重新生成开发证书。**Distribution 证书等 P-1 完成后直接在 Pro 上创建**，让最终发版机器从一开始就是唯一持有分发私钥的机器

### 第三阶段 · 验收（别省）

15. Glim iOS 真机跑通一次
16. Glim Gradle 构建产物与 CI 对齐（JDK 漂移检查）
17. Plume `app-dev`：`npm ci` + `pod install` + 跑起来
18. `plume-site` 本地起站，确认 audio-packs 到位
19. 确认 `artwork/store/composed/` 里 zh+en 全套截图都在
20. 在新机开一次 Claude Code，确认它还记得 Glim 的项目上下文——**记不得就说明第二节的路径没对齐**

---

## 五、Air 上要删什么

当前只剩 3.6G，即使不换机也必须清。按安全度分三档。

### 第一档 · 立即删，安全且可重建（约 31G）

| 项 | 回收 | 说明 |
| :--- | :--- | :--- |
| `~/Library/Developer/Xcode/iOS DeviceSupport/iPad7,5 17.7.11` | **6.6G** | 旧 iPad 调试符号，重连设备自动重建 |
| 两台模拟器的数据（erase，不删设备） | **8.4G** | Dev-iPhone17 5.6G + Dev-iPadPro13 2.8G |
| `~/Library/Containers/com.parallels.desktop.appstore` | **3.7G** | Parallels 从未启动过 |
| `~/Library/Caches/*workbuddy*BundleMigration` ×2 | **3.3G** | 纯更新缓存 |
| iMovie.app + GarageBand.app | **4.7G** | 从未打开 |
| `com.apple.wallpaper` 缓存 ×2 | **1.5G** | 壁纸缓存 |
| `~/Library/Caches/com.anthropic.claudefordesktop.ShipIt` | **859M** | 更新包缓存 |
| `/Library/Developer/CoreSimulator/Caches` | **3.0G** | dyld 缓存，自动重建 |
| Glim `shared/build` + `.gradle` + `androidApp/build` | **~1.2G** | Gradle 重建 |
| Plume `node_modules` ×2 + `ios/Pods` + `dist` + `.astro` | **~1.2G** | 重装重建 |

安全起步的两条：

```bash
rm -rf ~/Library/Developer/Xcode/iOS\ DeviceSupport/* && rm -rf ~/Library/Caches/com.workbuddy.workbuddy.BundleMigration ~/Library/Caches/com.tencent.workbuddy.mac.BundleMigration ~/Library/Caches/com.anthropic.claudefordesktop.ShipIt
```

```bash
xcrun simctl shutdown all && xcrun simctl erase all
```

清项目产物（**别删 `artwork/store`**）：

```bash
rm -rf ~/Developer/Glim/shared/build ~/Developer/Glim/androidApp/build ~/Developer/Glim/build ~/Developer/Glim/.gradle ~/Developer/Plume/app-dev/node_modules ~/Developer/Plume/app-dev/ios/Pods ~/Developer/Plume/plume-site/node_modules ~/Developer/Plume/plume-site/dist ~/Developer/Plume/plume-site/.astro
```

### 第二档 · 迁移完成后再删（需确认）

这些是应用数据，**换机验收通过之前不要碰**：

| 项 | 大小 | 备注 |
| :--- | :--- | :--- |
| `Application Support/Claude` | 8.3G | 桌面版数据，含会话缓存 |
| `Containers/com.microsoft.Powerpoint` | 5.5G | 异常大，多半是缓存 |
| Google Drive 本地缓存 | 6.4G | 改成「串流」而非「镜像」即可释放 |
| `Application Support/Google`（Chrome profile） | 4.0G | 登录 Google 账号后可重建 |
| `LarkShell` / `Notion` | 3.8G / 3.7G | 均为缓存为主 |

从未打开过的 app（累计约 8G，含数据目录）：OneNote、MiniMax Design、Photomator、AFFiNE、Listen1、DSH Desktop、zoom、VooV、TencentMeeting、wpsoffice、Parallels Desktop。

> `mdls` 的「从未打开」只说明 Spotlight 没有使用记录，不是绝对证据。删 app 前自己确认一眼。

### 第三档 · 必须保留

| 项 | 大小 | 原因 |
| :--- | :--- | :--- |
| `~/Library/Developer/Xcode/Archives` | 453M | **含 dSYM**，首发后符号化崩溃必需（Plume 9-9、Glim 9-11 ×2） |
| `/Library/Developer/CoreSimulator/Volumes`（iOS 26.5 runtime） | 16G | 删了要重下 7.9G，Glim iOS 验证靠它 |
| `Glim/artwork/store/` | 175M | 商店截图与素材，见 B 类 |
| `plume-site/public/audio-packs/` | 285M | 产品资产 |
| `Xcode.app` | 3.7G | — |
| `~/.claude/projects/`、`~/.ssh`、钥匙串 | 小 | 见 B/C 类 |

---

## 六、Air 的后续定位

M3/16G 不弱，别当废机。按现有双机分工（本机管代码审核与 iOS，Android 在另一台），三个合理角色：

**1. 干净环境的 iOS 验证机（首选）**
v1.0 马上要发，需要一台"从没装过 Glim"的机器做正式包首次启动验证——开发机上的 App 永远带着历史数据，测不出真实的首次引导流程（有 `首次引导流程设计 v1.md` 专门设计过）。抹盘后只装 Xcode，保持干净，专测这个 + TestFlight 冒烟。

**2. 常驻长跑机**
Actions 配额已经在 `chore/quota-and-privacy` 削减过。Air 插电常开，跑本地构建验证、`/code-review`、批量文案检查这类不需要交互的长任务，省配额也不占 Pro 资源。

**3. 写作与文档机**
Glim 根目录 30+ 份 md，Plume 有独立 docs 仓库。Air 无风扇续航长，纯写文档最舒服，只 clone `glim-focus` 和 `plume-docs` 即可，不需要 4G 构建环境。

**不建议**：留作 Android 构建机——Android 已在另一台，再开一条链只会加剧构建漂移。

> 若定位为 1 或 2：抹盘重装，只装 Xcode + git，200G 全新可用。
> 若不抹盘：至少执行第五节第一档，否则 Xcode 一次大更新就会卡住（现在只剩 3.6G）。
