# Glim Focus · App Store Connect 填写清单 v1

> 2026-09-11 · **只管 iOS**，Play 那边见《Google Play 发布操作手册》
> 按你在后台实际遇到的顺序排。文案正本在《提审文案》，这里是**照抄用**的操作单。
> 素材路径都相对 `artwork/store/composed/`（该目录不进 git，在 Mac 本地）。

---

## 〇、先确认账号状态

✅ **公司账号迁移已于 2026-09-13 完成**，Team ID 不变（`7APT78R6A9`），可以归档上传。

| # | 动作 | 状态 |
| :--- | :--- | :--- |
| 0-1 | 确认 Team ID。个人账号转公司账号，Team ID 不变 | ✅ 不变，仍为 `7APT78R6A9` |
| 0-2 | ~~改 `Config.xcconfig` → `TEAM_ID=<新 Team ID>`~~ | ✅ 无需改 |
| 0-3 | Xcode → Settings → Accounts 登录能管理该团队的 Apple ID（Admin 或 Account Holder），真机跑一次 Debug 确认自动签名能出证书 | ⬜ 新 Mac 上尚无任何签名证书，首次归档时由自动签名创建 |

> ⚠️ **不要在 Signing & Capabilities 里切换 Team**（尤其不要切到 None）。
> 工程里的 `DEVELOPMENT_TEAM` 必须保持 `"${TEAM_ID}"`，由 `Config.xcconfig` 统一提供。
> 一旦在界面上改过，Xcode 会把它写成空字符串，覆盖掉 xcconfig 的值，归档时报
> **「Signing for "iosApp" requires a development team」**（2026-09-13 在新 Mac 上实际踩过）。
> 下拉框里看不到团队时，去 Accounts 处理账号，不要在 Signing 页面里改。

---

## 一、App 信息（App Information）· 全局，不随版本

| 栏位 | 填什么 | 备注 |
| :--- | :--- | :--- |
| 名称（中） | `Glim Focus 微光猫 · 猫会写日记` | 22/30 |
| 名称（英） | `Glim Focus: Cat Timer & Diary` | 29/30 |
| 副标题（中） | `没有连续打卡，只有一本日记` | 13/30 |
| 副标题（英） | `Not a streak. A diary.` | 22/30 |
| 主要语言 | **简体中文** | |
| Bundle ID | `com.chaozheng.glim` | 逐字符核对 |
| 主类目 | 效率 / Productivity | |
| 次类目 | 健康健美 / Health & Fitness（可选） | 「不惩罚」的定位更贴这一类 |
| **版权** | `2026 <公司全称>` | ⚠️ **不要写 ©**（Apple 自己加），不要写 URL；等公司名确定 |
| 年龄分级 | 填问卷，目标 **4+** | 无任何需要分级的内容。⚠️ **In-App Controls 一节的 Parental Controls 与 Age Assurance 必须选 None** —— 2026-09-18 首次提审即因勾了 Parental Controls 被拒（Guideline 2.3.6），app 并无此功能。其余各项（暴力/恐怖/成人内容/赌博/用户生成内容/广告/不受限网页访问）同样全部为「无」 |

> ⚠️ **名称与副标题的改动要随版本一起提审**，不能像促销文本那样随时改。

---

## 二、定价与销售范围

| # | 栏位 | 填什么 |
| :--- | :--- | :--- |
| 2-1 | 价格 | **免费** |
| 2-2 | 销售范围 | 全球 |
| 2-3 | 中国大陆 | **取决于 ICP 备案**。未就绪就先取消勾选大陆区，其余区照常上架，备案下来再单独开 |

---

## 三、版本页 · 简体中文

### 文案（正本见《提审文案》§三、§五、§九、§十）

| 栏位 | 出处 | 注意 |
| :--- | :--- | :--- |
| 描述 | §三 完整描述·中文 | 开头是日记原句，别改成产品介绍 |
| 关键词（100 字符） | 见下 | **逗号后不加空格**，空格占字符 |
| 促销文本（170 字符） | §九 | 唯一改动不需重审的栏位 |
| 更新说明 | §十 | 首版写「这是什么」 |

关键词直接复制：

```
猫咪专注,养猫学习,猫番茄钟,治愈专注,陪伴,静心,计时器,自习,专注力,考研,时间管理,极简,猫奴,学习计时,番茄工作法,心流
```

### 截图 · 中文

**三个尺寸槽位都要传，缺一个就保存不了。**

| 槽位 | 尺寸 | 文件（按序号顺序传） | 张数 |
| :--- | :--- | :--- | :--- |
| iPhone 6.9″ | 1320×2868 | `AppStore_iPhone69_zh_1_remember` … `_7_setup` | 7 |
| iPhone 6.5″ | 1284×2778 | `AppStore_iPhone65_zh_1_remember` … `_7_setup` | 7 |
| iPad 13″ | 2064×2752 | `AppStore_iPad13_zh_1_remember` / `_2_home` / `_5_stats` / `_7_setup` | 4 |

顺序（文件名里的数字就是展示顺序）：

1. **它记得** ← 首图，转化权重最大
2. 首页
3. 专注中
4. 皮肤图鉴
5. 成就与指纹
6. 结算
7. 专注设置

> iPad 的编号跳号（1/2/5/7）是正常的 —— 编号沿用统一的展示顺序，
> 而 iPad 只拍了其中四屏。按数字从小到大传即可。

---

## 四、版本页 · English（新增本地化）

**不加英文本地化的话，非中文区用户看到的是中文描述。**

| 栏位 | 出处 |
| :--- | :--- |
| 描述 | §四 完整描述·English |
| 促销文本 | §九 English |
| 更新说明 | §十 English |

关键词：

```
cat focus,focus with cat,cozy focus,gentle timer,study with cat,calm study,pomodoro cat,gentle
```

截图同样三个槽位，把上面的 `_zh_` 换成 `_en_`。

---

## 五、App 隐私

| # | 问题 | 答案 |
| :--- | :--- | :--- |
| 5-1 | 是否收集数据 | **是**（PostHog 匿名使用分析） |
| 5-2 | 数据类型 | 仅「使用数据 → 产品互动」 |
| 5-3 | 是否与身份关联 | **否** |
| 5-4 | **是否用于追踪** | **否** ← 选错会与 `PrivacyInfo.xcprivacy` 冲突 |
| 5-5 | 隐私政策 URL | `https://glim-app.online/privacy` |

---

## 六、URL 与联系方式

| 栏位 | 值 | 必填 |
| :--- | :--- | :--- |
| 支持 URL | `https://glim-app.online/support` | ✅ |
| 营销 URL | `https://glim-app.online` | 可选 |
| 隐私政策 URL | `https://glim-app.online/privacy` | ✅ |

> 提审前和上架当天各点一次，确认都能打开。填了打不开的 URL 会被拒。

---

## 七、图片素材总表

| 素材 | 需要吗 | 来源 |
| :--- | :--- | :--- |
| 1024×1024 App 图标 | **不用单独上传** | App Store Connect 直接从构建包的 asset catalog 取；已确认 RGB 无 alpha 合规 |
| iPhone 6.9″ 截图 | ✅ 中英各 7 | `composed/AppStore_iPhone69_*` |
| iPhone 6.5″ 截图 | ✅ 中英各 7 | `composed/AppStore_iPhone65_*` |
| iPad 13″ 截图 | ✅ 中英各 4 | `composed/AppStore_iPad13_*` |
| App 预览视频 | 可选，首发不做 | — |
| 特色图 1024×500 | **Play 专用**，App Store 没有这一栏 | — |

素材不够时的备用：`composed/` 旁边的 `raw/` 是不带文案的裸截图，
万一审核觉得带标题的图不合适可以直接换。

重新生成（UI 改过之后必须重跑）：

```bash
python3 artwork/store/compose_store_images.py \
    artwork/store/raw artwork/store/composed iPhone69,iPhone65,iPad13
```

---

## 八、构建与提交

| # | 动作 | 注意 |
| :--- | :--- | :--- |
| 8-1 | 提审前本地验证 | 《正式发布检查清单》§三·B（B-05~B-09） |
| 8-2 | Xcode 目标设备选 **Any iOS Device (arm64)** | 选模拟器时 Archive 菜单是灰的 |
| 8-3 | Product → Archive → Distribute → App Store Connect | |
| 8-4 | 确认 `CFBundleVersion` 比上次上传大 | 被拒后重传也算一次 |
| 8-5 | 等 10–30 分钟构建出现在版本页 | 处理期间选不中 |
| 8-6 | 审核备注：无账号、无内购、不需要测试账号 | 《提审文案》§七 |
| 8-7 | 出口合规问题 | 已由 `ITSAppUsesNonExemptEncryption=false` 免答 |
| 8-8 | 发布方式选**手动发布** | 自己挑上架时间，便于配合宣发 |

---

## 九、顺带做掉（成本低、收益不确定但为正）

| # | 动作 |
| :--- | :--- |
| 9-1 | App Store Connect → 营销 → **提报编辑推荐**（水彩美术是编辑偏好类型，成本只有填表） |
| 9-2 | 上架后 D+3 看曝光→下载转化率，**< 2% 优先换首图**，不要先换关键词 |

---

## 十、不要做

| | 为什么 |
| :--- | :--- |
| 名称/关键词里堆 best、top、竞品名 | 直接拒审或降权 |
| 买评分 | 封号风险，且与产品立场相悖 |
| 截图里放「App Store 下载」角标或其他商店标识 | 违反素材规范 |
| 描述里承诺未实现的功能（如跨设备同步） | 与实际功能不符是常见拒审理由 |
