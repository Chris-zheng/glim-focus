# Glim+ 商店与付费墙文案（定稿）

> **日期**：2026-10-10 ｜ **适用**：v1.1 的唯一内购商品 `glim_plus_lifetime`
> **权威范围**：本文是 Glim+ 对外说什么的**唯一出处** —— 两端商店内购本地化、应用内 Paywall（T3）、设置页三态，都从这里抄。
> 商品 ID / 后台怎么配见《[A-3 RevenueCat 配置操作指引](../06-规划与路线/A-3-RevenueCat配置操作指引.md)》；
> 为什么这样划分见《[未来开发计划](../06-规划与路线/未来开发计划.md)》§二·B「免费 / Glim+ 划分」。

---

## 一、一句话与红线

> **免费版给你一只猫；Glim+ 把这份陪伴变得看得见、留得下。**

**安全线：卖环境，不卖猫。** 卖的是猫周围的世界（光、天气、相纸、装帧），
不卖猫本身（皮肤、姿态、形态、成长）—— 那些永远靠专注时间赚取。

这条线不只是内部约束，**它本身就是最好的卖点**：
竞品想抄「不卖进度」这句，就得放弃自己的收入。所以它要出现在付费墙上，不能只写在文档里。

### v1.1 实际包含什么（写文案只能写这些）

| 已上线（v1.1） | 代码落点 |
| :--- | :--- |
| 四套氛围：雨 / 雪 / 萤火 / 壁炉 | `domain/ambience` |
| **四套房间：雨天窗台 / 雪夜阁楼 / 夏夜萤火庭院 / 壁炉暖冬木屋**（装扮页可免费试看） | `domain/room/RoomCatalog.kt` 四条 `isPro = true` |
| **三款声景 + 一首毛毡钢琴**：雪夜微风 / 夏夜庭院 / 壁炉柴火 + `felt_piano` | `domain/sound/SoundCatalog.kt` |
| 三种拍立得日记卡版式：夜灯 / 牛皮纸 / 胶片 | `domain/card` |
| 去掉日记卡右下角的「Glim」落款 | `showStamp(isPro, wantStamp)` |
| **桌面小组件（双端）** | `domain/widget` + `widgetSnapshotFor(data, isPro)` |

> 小组件原计划在 v1.2，2026-10-17 拍板提前到 v1.1 并已加上权益门，
> 因此它**现在是可以写进文案的真实权益**，不属于「宣传未发布功能」。

> 房间与声景同理：两样都是 #115（Phase 2A/2B）落的，门禁在 `RoomCatalog` / `SoundCatalog` 里，
> 也是可以写进文案的真实权益。声景因此**从下面的「后续追加」里拿掉了** —— 它已经上线。

> 还有一件没进上表：地面配饰**奶油软垫**（`RoomStore.decorConfig` 的降级分支也归 Glim+）。
> 这件太小，不进付费墙也不进商店描述；但做权益核对时别漏了它。

**后续追加**（灵动岛 / 一年之书 / 时光机）属于 v1.2+，
**只能出现在应用内的承诺里，不能写进商店内购描述** —— 商店描述宣传未发布功能会被 Apple 以 2.3.x 打回。

### ⚠️ 一句**不能说**的话：买一次双端通用

v1.1 用 RevenueCat 匿名 App User ID（账号在 v1.2），**购买是平台绑定的**：
iOS 上买的在 Android 上既查不到也恢复不了。
所以「买一次，以后新增的 Glim+ 内容都包含」可以说（那是**时间**维度的承诺），
但**不能**延伸成「一次购买，手机平板安卓都能用」（那是**平台**维度，v1.1 做不到）。
依据见《[A-3 配置操作指引](../06-规划与路线/A-3-RevenueCat配置操作指引.md)》§六.4。

---

## 二、商店内购本地化（可直接粘贴）

### App Store Connect

显示名 ≤ 30 字符、描述 ≤ 45 字符，**每个语言各一套**，两者**不得相同**（相同会被 2.3.2 打回）。

| 语言 | 字段 | 文案 | 长度 |
| :--- | :--- | :--- | ---: |
| 简体中文 | 显示名 | `Glim+ 永久版` | 9 |
| 简体中文 | 描述 | `同一只猫，不同的世界：四套氛围与三种日记卡版式。` | 24 |
| English | Display Name | `Glim+ Lifetime` | 14 |
| English | Description | `Four ambiences, three card styles, forever.` | 43 |

### Google Play

名称 ≤ 55 字符（官方建议 ≤ 20 才能单行显示），描述 ≤ 200 **单字节**字符 ——
中文按 UTF-8 一字三字节算，所以中文描述必须压在 **66 字以内**。

| 语言 | 字段 | 文案 | 长度 |
| :--- | :--- | :--- | ---: |
| 简体中文 | 名称 | `Glim+ 永久版` | 9 字 |
| 简体中文 | 描述 | `同一只猫，不同的世界：雨、雪、萤火、壁炉四套氛围，三种拍立得日记卡版式与去落款。一次购买，永久有效；不卖皮肤与成长。` | 58 字 / 174 字节 |
| English | Name | `Glim+ Lifetime` | 14 |
| English | Description | `Same cat, a different world: rain, snow, fireflies and fireplace ambiences, plus three polaroid diary-card styles and no watermark. One purchase, yours for good. Skins and growth are never sold.` | 194 |

> Play 的商品名里**不要**出现 Google / Play 字样，也不要写应用名，不要用 `[] () * <> {} _` 这类符号。

---

## 三、应用内付费墙（T3 落地时照抄）

**第一触点是「第一次想分享日记卡」时**，不是第 7 天读信那一刻 ——
读信的情绪是「被记住」，不是「想拥有」，在那里弹全屏付费墙会毁掉整个仪式。
读完信后只留一行小字入口。

### 简体中文

| 位置 | 文案 |
| :--- | :--- |
| 标题 | 它一直都在，只是现在，你能随时看见它。 |
| 权益 1 | **四套氛围**　雨、雪、萤火、壁炉 —— 同一只猫，不同的世界 |
| 权益 2 | **四套房间**　雨天窗台、雪夜阁楼、夏夜萤火庭院、壁炉暖冬木屋 —— 装扮页可先免费试看 |
| 权益 3 | **三款声景与一首钢琴**　雪夜微风、夏夜庭院、壁炉柴火，加一首舒缓毛毡钢琴 |
| 权益 4 | **三种日记卡版式**　夜灯、牛皮纸、胶片 |
| 权益 5 | **去掉落款**　日记卡上不再有「Glim」印章 |
| 权益 6 | **桌面小组件**　它在桌面上陪着，今天陪了多久一眼就看见 |
| 承诺 | 买一次，以后新增的 Glim+ 内容都包含，不再收费。 |
| 底线 | 不含任何皮肤与成长内容 —— 那些永远靠专注时间赚取。 |
| 主按钮 | 一次买断 |
| 次按钮 | 恢复购买 |
| 脚注 | 一次性付费，不是订阅，不会自动续费。 |

### English

| 位置 | 文案 |
| :--- | :--- |
| Title | It was always here. Now you can see it whenever you like. |
| Benefit 1 | **Four ambiences**　Rain, snow, fireflies, fireplace — same cat, a different world |
| Benefit 2 | **Four rooms**　Rainy Window, Snowy Attic, Firefly Veranda, Fireplace Cabin — preview all four for free |
| Benefit 3 | **Three soundscapes and a piano**　Snowy Wind, Night Courtyard, Hearth Crackle, plus a soft felt piano |
| Benefit 4 | **Three diary-card styles**　Night lamp, kraft, film |
| Benefit 5 | **No mark**　Your diary cards lose the little “Glim” stamp |
| Benefit 6 | **Home screen widget**　It stays on your home screen, with today’s minutes in plain sight |
| Promise | Buy once. Everything added to Glim+ later is included. |
| Floor | No skins, no growth — those are always earned with focused time. |
| Primary | Buy once |
| Secondary | Restore purchase |
| Footnote | A one-time purchase, not a subscription. Nothing renews. |

> 六条的排法：**环境**（氛围·房间·声景）→ **日记卡**（版式·落款）→ **桌面**。
> 房间名与声景名直接用装扮页 / 声音设置页里的同一批 string（`room_*`、`sound_track_*`、`sound_bgm_toggle`）——
> 买家在付费墙上看到的词，要和他点进去之后看到的一样。

**价格不写进任何一句文案**：价格由系统按地区显示，写死在文案里既会过期，也会在调价/早鸟结束时变成谎言。
当前定价（2026-10-21）**单一价 $6.99 / ¥28 / SGD 7.98**，**不设早鸟与原价两档** —— 文案里不要出现「限时」「原价」字样。价格只在**商店后台**配置，付费墙显示系统返回的本地化价格。

---

## 四、设置页三态（代码里已有的两条）

| 状态 | key | 简体中文 | English |
| :--- | :--- | :--- | :--- |
| 已购买 | `pro_owned` | Glim+ 已解锁，永久有效 | Glim+ is yours, for good |
| 未购买 | `pro_locked` | Glim+ 尚未解锁 | Glim+ is not unlocked yet |
| 开关关闭 | — | 整块不显示（`FeatureFlags.PRO_ENABLED = false`） | — |

> `pro_locked` 的措辞待 T3 一并复核：「尚未解锁」略带「你缺了点什么」的暗示，
> 与「免费版必须完整而非残缺」的原则有轻微张力。替代方向：「Glim+：四套氛围与三种日记卡版式」。
> 现在不改 —— 改文案要双端同改并重跑键对齐，放到 T3 做付费墙时一次性处理。

---

## 五、禁用写法（逐条都有代价）

| 不要写 | 为什么 |
| :--- | :--- |
| 「解锁全部功能」「完整版」 | 会把免费版说成残缺品，与整个产品定位相反 |
| 商店描述里提未发布功能（灵动岛 / 一年之书 / 时光机） | Apple 以 2.3.x 打回；承诺只能留在 app 内 |
| 任何「订阅」「会员」「续费」字样 | 这是一次性买断，说成订阅会直接引发退款与差评 |
| 文案里写死价格 | 地区价不同、早鸟会结束，写死必然过期 |
| 显示名与描述写成同一句 | Apple 2.3.2 明确会打回 |
| 把拍立得基础版式说成付费内容 | 基础版式永远免费，这是唯一的获客回路 |
| 「一次购买，双端通用」 | v1.1 匿名 ID 平台绑定，做不到；跨端要等 v1.2 账号 |

---

## 六、字数上限与来源（2026-10-10 核实）

- [App Store Connect · 内购信息](https://www.developer.apple.com/help/app-store-connect/reference/in-app-purchases-and-subscriptions/in-app-purchase-information) ——
  显示名 30 / 描述 45 的数字来自 Apple 开发者论坛中引用的审核回执；Apple 的产品页指南另给过 35 / 55，
  口径不一致，**以 App Store Connect 里字段自带的计数器为准**，本文按更严的 30 / 45 写。
- [Google Play · 创建一次性商品](https://developer.android.com/guide/playpoints/create-products-one-time) ——
  名称建议 ≤ 20、上限 55；描述 ≤ 200 单字节字符。
- [App Store 产品页指南](https://developer.apple.com/app-store/product-page/)

## 七、修订记录

- **2026-12-22**：§一 与 §三 补上**四套房间**与**三款声景 + 一首毛毡钢琴**（#115 落的，门禁早就在，
  只有文案没跟上）；§三 同时补上**桌面小组件** —— 它在 §一 里有，在付费墙那张表里一直缺。
  至此 §三 的六条与 `PaywallScreen.kt` 的六个 `BenefitRow` 逐条对齐。
  声景从 §一 的「后续追加 v1.2+」里拿掉，§五 的「未发布功能」例子换成真正还没发的那三样。
  起因：应用内付费墙曾比商店描述少卖两样（《v1.1 提交素材包》§11.1 记了这笔；那份文档还在 `docs/v11-store-assets` 上，
  本文先不链过去，免得在 main 上是条死链）。
  **§二 的两端内购描述没动** —— 那是有字数上限的商店后台字段，加字要重算长度并回后台改，单独定。

- **2026-10-20**：§一 补上**桌面小组件**（10-17 拍板提前到 v1.1，已加权益门）；
  新增一条红线「**不能说买一次双端通用**」—— 匿名 ID 是平台绑定的，
  这句话一旦出现在商店描述里就是不实承诺。

- **2026-10-10**：新建。v1.1 内容按已落地的氛围包（PR #70）与拍立得版式（PR #72）写定。
