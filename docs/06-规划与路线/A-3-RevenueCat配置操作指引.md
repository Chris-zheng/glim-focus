# RevenueCat 配置指南（Glim Focus v1.1）

> **版本**：2.1（2026-10-22 补 §3 凭证排障）｜ **性质**：操作手册 —— **在三个后台里点**，不写代码
> **适用**：v1.1 唯一的内购商品 `glim_plus_lifetime`
>
> | 本文负责 | 本文不负责 |
> | :--- | :--- |
> | ASC / Play Console / Google Cloud / RevenueCat 四个后台怎么配 | 代码怎么接 → 《[A-5 接法验证](A-5-RevenueCat-KMP接法验证.md)》§六 |
> | 配完要交回给开发的值 | 对外文案 → 《[Glim+ 商店与付费墙文案](../04-发布与运维/Glim+商店与付费墙文案.md)》 |
> | 沙盒怎么验、哪些坑 | 任务顺序与 DoD → 《[v1.1 开发计划](v1.1开发计划.md)》 |
>
> 后台菜单名以 2026-10-20 核实的官方文档为准。Apple / Google 改版频繁，**找不到就按 §10 的来源重新定位，不要凭记忆点**。

---

## 1. 先看这张时间表

有两处**必须等**，决定了整件事的顺序。先做要等的，别留到最后。

| 顺序 | 步骤 | 耗时 | 为什么排这儿 |
| :-- | :--- | :--- | :--- |
| ① | §3 Google Cloud 服务账号 | 点完 10 分钟，**生效要等最多 36 小时** | 最长的等待，第一天就要做掉 |
| ② | §4 ASC 建商品 + 提交审核 | 30 分钟，**审核要等** | 审核通过前 SDK 查不到商品 |
| ③ | §5 ASC 内购密钥 | 10 分钟 | 不依赖别的 |
| ④ | §6 Play 建商品 | 15 分钟 | 不依赖别的 |
| ⑤ | §7 RevenueCat 项目结构 | 20 分钟 | 要等 ①②④ 都就绪 |
| ⑥ | §8 退款通知 | 20 分钟 | 要等 ① 满 36 小时，否则连接会报错 |
| ⑦ | §9 沙盒验证 | 半天 | T2 代码接完之后 |

**开工前确认三件已经就绪的事**：

- ASC 付费应用协议、税务与银行信息已结清（2026-10-05 闭环）—— 这是总闸，没过的话商品建了也查不到
- Play 商户账号已绑定（1.0 已正式上架）
- 代码侧权益层已在 main（`domain/pro/Entitlements.kt`）—— RevenueCat 接进来只替换这一层的 store 实现，不引入第二套状态

---

## 2. 先把名字定死

改名意味着两端重建商品、重新过审。**现在定，以后不动。**

| 项 | 值 |
| :--- | :--- |
| Entitlement ID | `glim_plus` |
| 商品 ID（**两端同名**） | `glim_plus_lifetime` |
| Offering ID | `default` |
| Package | `$rc_lifetime`（RevenueCat 预置的 Lifetime 类型） |
| iOS Bundle ID | `com.chaozheng.glim` |
| Widget Bundle ID | `com.chaozheng.glim.widget` |
| App Group | `group.com.chaozheng.glim` |
| 对外展示名 | **Glim+**（不叫「专业版」「会员」——它不是会员制） |

**商品只有一个**：一次买断全部、含后续追加，不做任何单项商品（2026-10-05 拍板）。

**价格**（2026-10-21 拍板）：**单一价 $6.99 / ¥28 / SGD 7.98**，**不设早鸟与原价两档**。
两端都只能选固定价位点，按最接近的选，选完把实际值回填《最终宣发文案》。

---

## 3. Google Cloud：服务账号（最先做，要等 36 小时）

RevenueCat 靠它读 Play 的订单与退款。官方给了两条路，**优先用自动脚本** —— 手动步骤多、最容易漏权限。

1. 按官方文档在 **Google Cloud Shell** 跑 RevenueCat 给的脚本，产出 `revenuecat-key.json`
   - 脚本会启用 5 个 API（Cloud Resource Manager、IAM、**Google Play Android Developer**、
     **Play Developer Reporting**、**Pub/Sub**），建服务账号 `revenuecat-service-account`，
     授 `roles/pubsub.editor` + `roles/monitoring.viewer`，并把密钥存成 `revenuecat-key.json`
   - 在 Cloud Shell 编辑器的文件树里右键该文件 → **Download**
   - 手动路线：API Library 里启用 **Google Play Android Developer API** 与
     **Google Play Developer Reporting API** → IAM & Admin → Service Accounts 建账号，
     加 **Pub/Sub Editor** 与 **Monitoring Viewer** 两个角色 → Manage Keys → Add Key → JSON
     （若建 Pub/Sub 主题时报权限不足，把角色换成 **Pub/Sub Admin**）
   - ⚠️ **API 必须和 JSON 里的 `project_id` 在同一个 Cloud 项目**。开在别的项目会一路红到 36 小时之后才发现白等
2. **Play Console → Users and permissions → Invite user**，邮箱填 **JSON 里的 `client_email`**
   （形如 `revenuecat-service-account@<project>.iam.gserviceaccount.com`），**不是自己的 Google 账号**

   ⚠️ **这一步最容易整个漏掉。** 2026-10-22 我们卡了一天半，原因就是 Cloud 侧建好了账号，
   但从没在 Play Console 里邀请过 —— 后台看不出任何异常，三条检查一起红。

   - **App permissions**：把本 app 加进去。**没有 app 访问权时，下面四项勾得再全也没用**
   - **Account permissions**（四项，注意是**账号级**，授在 App permissions 下不算数）：

     | 权限 | 为什么需要 |
     | :--- | :--- |
     | View app information and download bulk reports (read-only) | 读 app 与商品目录 |
     | View financial data, orders, and cancellation survey responses | 校验购买、读订单 |
     | Manage orders and subscriptions | **购买校验与退款/撤销都要它** —— §8 依赖；它也是三条检查里最后变绿的那条所差的权限 |
     | Manage store presence（在 Store presence 分类下） | 仅 RC 的 Product Editor 需要；我们商品手工建，可不给 |

   > 本节此前只写了中间两项（2026-10-21 更正）。已经邀请过而漏勾的，
   > 在 Users and permissions 里编辑该账号补上即可，不用重建。
3. **RevenueCat → Apps → 你的 Play Store app** → **Service Account Credentials JSON** 上传 JSON → 保存
4. 点 JSON 下方的状态标签打开 **Credentials Validation Details** → **Check credentials** 重跑校验


### 3.1 先确认用哪个 Cloud 项目（选错要重做一遍）

服务账号建在哪个项目里，决定了 §8 的 Pub/Sub 主题能不能用 —— **主题和服务账号必须在同一个项目**，
否则账号对主题没有权限，连接时报 server error，而错误信息不会告诉你是项目选错了。

所以顺序是：

1. 先看 **Play Console → Monetize → Monetization setup** 里是否已经关联了一个 Cloud 项目
   （以前配过 RTDN 就会有）。**有就用那个**
2. 没有的话随便建一个新项目，名字无所谓，但记下 **Project ID** —— 后面要用的是它，
   **不是**项目名，也不是项目编号（Project Overview 里三个值排在一起，很容易拿错）

### 3.2 脚本（可直接粘进 Cloud Shell Editor）

官方的脚本在它文档页上；下面这份是按同一组操作自己写的，差别是**可重复跑**
（已存在的服务账号与已授的角色不会报错中断），并且跑完直接把要邀请的邮箱打出来。

```bash
#!/usr/bin/env bash
# RevenueCat 用的 Play 服务账号：建号 → 授权 → 导出 JSON。
# 在 Google Cloud Shell 里跑：bash credentials.sh
set -euo pipefail

# ① 改成你的 Cloud 项目 ID（不是项目名，也不是项目编号）
#    Google Cloud Console → Project Overview → Project ID
PROJECT_ID="改我"

SA_NAME="revenuecat-service-account"
SA_EMAIL="${SA_NAME}@${PROJECT_ID}.iam.gserviceaccount.com"
KEY_FILE="revenuecat-key.json"

echo "▶ 项目：$PROJECT_ID"
gcloud config set project "$PROJECT_ID" >/dev/null

echo "▶ 启用 API（5 个，少一个都会在后面某步报权限）"
gcloud services enable \
  cloudresourcemanager.googleapis.com \
  iam.googleapis.com \
  androidpublisher.googleapis.com \
  playdeveloperreporting.googleapis.com \
  pubsub.googleapis.com

echo "▶ 建服务账号（已存在就跳过）"
gcloud iam service-accounts create "$SA_NAME" \
  --display-name="RevenueCat" 2>/dev/null || echo "  已存在，跳过"

echo "▶ 授角色：pubsub.editor + monitoring.viewer"
for ROLE in roles/pubsub.editor roles/monitoring.viewer; do
  gcloud projects add-iam-policy-binding "$PROJECT_ID" \
    --member="serviceAccount:${SA_EMAIL}" \
    --role="$ROLE" \
    --condition=None >/dev/null
  echo "  ✓ $ROLE"
done

echo "▶ 导出 JSON 密钥 → $KEY_FILE"
gcloud iam service-accounts keys create "$KEY_FILE" --iam-account="$SA_EMAIL"

echo
echo "完成。要邀请进 Play Console 的邮箱是："
python3 -c "import json;print(json.load(open('$KEY_FILE'))['client_email'])"
echo
echo "现有密钥（每跑一次本脚本都会多一把，多余的记得删）："
gcloud iam service-accounts keys list --iam-account="$SA_EMAIL" --managed-by=user
```

跑法：Cloud Shell 终端里 `bash credentials.sh`。每步都会打印状态，中途失败就修了再跑 ——
脚本是幂等的，重跑不会把前面做好的搞坏（**唯一的例外是最后那把密钥：每跑一次就多一把**，
用末尾打印的列表确认，多余的用 `gcloud iam service-accounts keys delete <KEY_ID> --iam-account=...` 删掉）。

### 3.3 下载与交接

1. Cloud Shell Editor 左侧文件树 → 右键 `revenuecat-key.json` → **Download**
2. 把它传到 RevenueCat（§3 第 3 步）
3. 传完**删掉本地那份**。它等价于一把能读你 Play 订单的钥匙 ——
   不进仓库、不进聊天工具、不进任何 AI 工具的输入框
4. JSON 里只有 `client_email` 是要往外填的（§3 第 2 步邀请它）。
   想取这一个值而不打开整个文件：

   ```bash
   python3 -c "import json;print(json.load(open('revenuecat-key.json'))['client_email'])"
   ```

### 3.4 这一步的四种失败

| 报错 | 原因 | 处理 |
| :--- | :--- | :--- |
| `Billing must be enabled` / 启用 Pub/Sub 失败 | 项目没绑结算账号 | 绑一个。Pub/Sub 这点用量在免费额度内，但 API 要求项目可计费 |
| `Service account key creation is disabled` | 组织策略 `iam.disableServiceAccountKeyCreation` 开着（多半不是谁手动设的，而是 Google 的 Secure by Default 自动加的） | 见 §3.5 —— **2026-10-21 实际撞上了这一条** |
| `PERMISSION_DENIED` on `add-iam-policy-binding` | 当前账号在该项目不是 Owner / Project IAM Admin | 换成有权限的账号，或让项目 Owner 代跑 |
| 脚本跑通，但 §8 连 Pub/Sub 报 server error | 项目开了 **Domain Restricted Sharing** | 见 §8 的坑表 |

### 3.5 撞上 `iam.disableServiceAccountKeyCreation`（2026-10-21 实战）

报错原文：

```
Service account key creation is disabled
An Organization Policy that blocks service accounts key creation has been
enforced on your organization.
Enforced Organization Policies IDs: iam.disableServiceAccountKeyCreation
```

**不是你配错了。** 这是 Google 的 **Secure by Default** 对较新组织自动加的约束 ——
服务账号密钥是长期有效的明文凭据，确实该默认禁掉。

但 RevenueCat 读 Play 订单**只支持服务账号 JSON**（不支持 Workload Identity
Federation 之类的无密钥方案），所以这把钥匙必须造出来。两条路：

#### 路线 A（推荐）：只给这一个项目开个口子，建完就关回去

组织策略可以被子资源覆盖 —— 在**项目级**写一条 `enforce: false`，
影响面只有这个项目，组织其他项目照旧受保护。

先确认身份与组织：

```bash
gcloud config get-value account
gcloud organizations list
# 看自己在组织上有哪些角色（需要 roles/orgpolicy.policyAdmin）
gcloud organizations get-iam-policy <ORG_ID> \
  --flatten=bindings[].members \
  --filter="bindings.members:$(gcloud config get-value account)" \
  --format='value(bindings.role)'
```

没有 `roles/orgpolicy.policyAdmin` 的话，先在**组织**这一层把这个角色授给自己
（Console → IAM & Admin → IAM，顶部资源选择器切到组织，不是项目）。

然后写覆盖策略：

```bash
PROJECT_ID="你的项目ID"
cat > /tmp/allow-sa-keys.yaml <<EOF
name: projects/$PROJECT_ID/policies/iam.disableServiceAccountKeyCreation
spec:
  rules:
  - enforce: false
EOF
gcloud org-policies set-policy /tmp/allow-sa-keys.yaml

# 确认生效（看 effective 而不是 describe，后者只看本层有没有策略）
gcloud org-policies describe iam.disableServiceAccountKeyCreation \
  --project="$PROJECT_ID" --effective
```

生效后重跑 §3.2 的脚本。**拿到 JSON 之后把口子关回去** ——
约束只拦「创建」，已经创建的密钥继续可用：

```bash
gcloud org-policies delete iam.disableServiceAccountKeyCreation --project="$PROJECT_ID"
```

> Console 路线：IAM & Admin → **Organization Policies** → 搜
> `disableServiceAccountKeyCreation` → **Manage policy** → Override parent's policy
> → Add rule → Enforcement **Off** → Set policy。
> ⚠️ 顶部资源选择器要先切到**那个项目**，否则改的是整个组织。

#### 路线 B：换一个不属于该组织的项目

用个人 Google 账号（非 Workspace 域账号）新建的项目不隶属任何组织，
因此不受组织策略约束。代价是这个项目也要同时承载 §8 的 Pub/Sub 主题
（主题与服务账号必须同项目），所以**要在跑脚本之前就决定**，否则 §8 还得重来。

组织策略改不动（不是 Policy Admin、或公司有合规要求）时走这条。

---

### 3.6 Play 凭据报 invalid：别猜，直接问 Google

RevenueCat 的 Credentials Validation 把 Google 返回的各种原因**统一折叠**成一句
`The caller does not have permission`。而真实原因至少四种，处理方式完全不同：

| 真实原因 | 怎么修 |
| :--- | :--- |
| Cloud 项目没链接到 Play 开发者账号（**多半已不适用**，见下方说明） | Play Console → **Setup → API access** |
| 服务账号没被邀请，或邮箱填错 | §3 第 2 步（邮箱必须等于 JSON 的 `client_email`） |
| **App permissions 里没加这个 app** | 同上。缺它时账号权限勾得再全也没用，三项检查会全挂 |
| 还在 36 小时传播窗口里 | 等，**不要重传 JSON** |

> ⚠️ **关于「项目链接」（2026-10-22 查证后更正）**：Google 现行的
> [Play Developer API 入门文档](https://developers.google.com/android-publisher/getting_started)
> 明确写着**已经不需要**把开发者账号链接到 Cloud 项目 —— 现在只要
> ① 在某个 Cloud 项目里启用 Google Play Android Developer API，
> ② 把服务账号邮箱邀请进 Play Console。
> `projectNotLinked` 这个 reason 仍在 API 的错误集合里（老账号/边缘情况会命中），
> 所以它仍然值得作为一种可能，但**不该当成首要怀疑对象**。
> 本文此前的措辞（「光邀请服务账号不够，项目本身也要链接」）按旧流程写的，不准确。

症状一样，靠猜只能一个个试。所以绕开 RevenueCat，用同一把密钥**直接打
androidpublisher 的两个端点**，看 Google 的原始错误（里面有 `reason` 字段，那才是答案）：

```bash
# 在 Cloud Shell 里，revenuecat-key.json 所在目录
python3 check_play_service_account.py
```

脚本在仓库里：[`tools/check_play_service_account.py`](../../tools/check_play_service_account.py)
（上传到 Cloud Shell，或直接把内容粘过去）。它只读密钥文件，不上传、不打印私钥。

两个端点对应 RevenueCat 那两项检查：

| 端点 | 对应 RevenueCat 的检查 | 需要的权限 |
| :--- | :--- | :--- |
| `.../applications/<包名>/inappproducts` | Can read the Google Play in-app product catalog | View app information and download bulk reports (read-only) |
| `.../applications/<包名>/subscriptions` | Can read the Google Play subscription catalog and base plans | View financial data, orders, and cancellation survey responses |

读法：

- **两个都 HTTP 200** → 权限是对的，RevenueCat 还报 invalid 就只剩传播窗口，等就行
- **403 + `reason: projectNotLinked`** → 项目链接问题，和权限无关。
  按现行流程这一种本不该出现；真出现了就去 Play Console → Setup → API access 看
  （对照时注意：那页显示的是**项目编号**，而 JSON 里是 `project_id`，
  用 `gcloud projects describe <project_id> --format='value(projectNumber)'` 换算）
- **403 + `permissionDenied` / `PERMISSION_DENIED`** → 权限真的不够，或邀请还没生效
- **401** → 密钥无效或已被删
- **404** → 包名写错了

⏳ **最多 36 小时生效。** 期间报 `Invalid Play Store credentials`（503 / 521），或后台三条检查变红，**是正常的，不要反复重配**。
这 36 小时也是 §8 的前置：不满 36 小时去连 Pub/Sub 会报凭据错误。

**等不及的三招（按这个顺序试）**

1. **手动重跑验证**：RC → Apps → Play Store app → 上传 JSON 那栏下方的状态标签（如 `Credentials need attention`）→ **Credentials Validation Details** → 点 **Check credentials**。
   这个弹窗同时显示 **Project ID / Private Key ID / Client Email**，正好用来核对上传的是不是那一份 JSON。
2. **官方加速技巧**（官方文档第 3 步 info 注记）：Play Console → app Dashboard → **Monetize** → **Products** → **Subscriptions / In-app products** → 把**任意一个商品的描述改一下并保存** → 等 3–5 分钟 → 回 RC 点 **Check credentials** → 生效后把描述改回。
   原理是逼 Google 刷新该开发者账号的 API 授权缓存。官方原文：「不保证成功，但历史上对不少人有效」。
3. **核对服务账号状态**：Cloud Console → IAM & Admin → Service Accounts，看是否 **Enabled**。Google 检测到密钥泄露会**自动禁用**账号；这种情况官方建议**重新生成** JSON，而不是重新启用。

**判定标准：三条都要绿**

> 本节原来写「只看 in-app product catalog 变绿，另两条订阅检查可能长期红、不是配置错」。
> **这是错的，2026-10-22 已实测推翻** —— 权限补齐后三条全绿。

`Can validate Google Play subscription purchases` 名字里带 subscription，但
**RevenueCat 校验一次性商品的购买走的是同一组 Android Publisher 权限**。
没有它，沙盒里买成功了 RC 也验不了单、权益不会解锁 ——
它是三条里唯一决定「购买能否生效」的一条，**不能当成可忽略的订阅检查**。

它最后才绿是正常的：三条需要的权限并不相同，而它多依赖一个
`Manage orders and subscriptions`。补完权限后会看到两条先绿、它后绿。
把它当成探测端点的噪声忽略掉，只会把真正的配置缺口藏起来。

> 凭证没绿之前，RC 拿不到 Offering → 付费墙不可购买、诊断行显示 `NO_OFFERINGS` / `PRODUCT_UNAVAILABLE`，属预期状态。
> 这段时间先跑 iOS 侧，Android 只验非购买路径（详见《[v1.1 沙盒验收清单](../04-发布与运维/v1.1-沙盒验收清单.md)》§0.1）。

---

## 4. App Store Connect：建商品

1. ASC → 你的 App → **Monetization → In-App Purchases** → 「+」
2. 类型选 **Non-Consumable（非消耗型）**

   ⚠️ **不是** Auto-Renewable Subscription。订阅整块推到 v1.2；**选错类型不可改，只能换新 ID 重建**。
3. **Product ID**：`glim_plus_lifetime`；Reference Name 随意（仅后台可见）
4. 价格：选 **$6.99** 对应的价位点（中国区 **¥28**、新加坡 **SGD 7.98**，见 §2）
5. **本地化至少两条**（简体中文 + 英文）：文案直接抄《[Glim+ 商店与付费墙文案](../04-发布与运维/Glim+商店与付费墙文案.md)》§二

   ⚠️ **显示名与描述不得相同** —— Apple 以 Guideline 2.3.2 打回过这种写法。
6. **审核信息**：Paywall 那一屏的截图 + 审核备注

   ⚠️ 没有截图提交不了。截图要用**真实价格**重拍，别用占位价。
7. 状态推进到 **Ready to Submit**

内购可随版本一起提交，也可单独提交审核；**无论哪种，审核通过前 SDK 查不到这个商品**（Offering 会是空的，那不是代码 bug）。

---

## 5. App Store Connect：内购密钥（RevenueCat 的钥匙）

RevenueCat 走 StoreKit 2，**不配这把钥匙交易记不上账**。

1. ASC → **Users and Access → Integrations → In-App Purchase** → **Generate In-App Purchase Key**
2. 下载 `.p8`。**只能下载一次**，丢了只能作废重建。按密码对待：不进仓库、不进聊天工具
3. 同页顶部记下 **Issuer ID**

   看不到的话，在同一区域随便建一把 App Store Connect API Key，Issuer ID 就会显示出来（两种 key 共用同一个 Issuer ID）
4. **RevenueCat → Apps & providers → 你的 iOS app → In-app purchase key configuration** → 上传 `.p8` + 填 Issuer ID
5. 确认该区域显示 **valid**。报错通常是 `.p8`、Key ID、Issuer ID 三者对不上

> **App Store Connect API Key 与 In-App Purchase Key 是两把不同的钥匙**，别混用。

### 5.1 两把钥匙各自解决什么（2026-10-21 用 MCP 核实的现状）

RevenueCat 后台 iOS app（`appdf7614978d`）当时三项全空。

> **2026-10-21 已补齐**：两把 key 经 `validate-app-credentials` 均为 **valid** ——
> `app_store_subscriptions_key`（格式 + 权限两项）、
> `app_store_connect_key`（格式 / list apps / get subscriptions info 三项）。
> vendor number 仍为空，只影响财务报表对账，可后补。
> ASC key 生效后 `get-product-store-state` 才读得到商品 —— 这就是它解锁的能力。


| RevenueCat 字段 | 对应哪把钥匙 | 缺了会怎样 | 优先级 |
| :--- | :--- | :--- | :--- |
| `subscription_key_configured` | **In-App Purchase Key**（§5 这把，`.p8` + Issuer ID） | **买了不记账** —— StoreKit 2 的交易传不上去，用户付了钱拿不到权益 | 🔴 必须，最高 |
| `app_store_connect_api_key_configured` | **App Store Connect API Key**（Users and Access → Integrations → **App Store Connect API**，另一把 `.p8` + 同一个 Issuer ID） | RC 读不到 ASC 的商品与价格状态（`get-product-store-state` 直接报 `credentials are missing`）；商品导入、价格同步都不可用 | 🟠 强烈建议 |
| `app_store_connect_vendor_number` | 上面那把 API Key 配好后可填 | 财务报表对不上账 | 🟡 可后补 |

两把 key 的 **Issuer ID 是同一个**，都在 Users and Access → Integrations 页顶部。
上传位置也在同一处：**RevenueCat → Apps → 你的 App Store app**，
分别是 **In-app purchase key configuration** 与 **App Store Connect API** 两个区块。

> 核对方式：`list-apps`（RevenueCat MCP）里这三个字段会从 `false` / `null` 变成 `true` / 有值。

---

## 6. Play Console：建商品

⚠️ **先传一个声明过 BILLING 的包，否则这一页是空的。** Play 的原话是
「To add one-time products, you need to add the BILLING permission to your APK」——
它要求**已上传的** APK/AAB 里有 `com.android.vending.BILLING`。这条权限正常由
Play Billing Library 合并进来；v1.1 的 `androidApp/src/main/AndroidManifest.xml`
已手写一条，先传一个**内部测试**包即可解锁本页（versionCode 7，见
《[GooglePlay 发布操作手册](../04-发布与运维/GooglePlay发布操作手册.md)》§二）。

1. **Monetize with Play → Products → One-time products** → 新建
2. Product ID 填**同样的** `glim_plus_lifetime`，价格与名称/描述见文案文档
   （中文描述压在 **66 字**内 —— Play 的 200 字符是**单字节**口径，CJK 一字三字节）
3. **激活（Active）** —— 未激活的商品 RevenueCat 导不进来

---

## 7. RevenueCat：项目结构

1. 建 Project（一个 Glim 项目，底下挂两个 app）
2. 加 **App Store app**（`com.chaozheng.glim`）与 **Play app**（同包名）
3. **Products**：把两端的 `glim_plus_lifetime` 导入 / 录入
4. **Entitlements**：建 `glim_plus`，**两个商品都挂上去**

   挂漏一个的后果：那一端买完 `glim_plus` 不生效，等于买了没用。

   > ⚠️ **挂齐 ≠ 能跨端。** v1.1 用 RevenueCat **匿名 App User ID**（账号体系在 v1.2），
   > 匿名 ID 是**设备/平台绑定**的：iOS 上买的，Android 上既查不到也恢复不了 ——
   > Apple 的凭据在 Android 无从查询，反之亦然。
   > 同一端换机/重装可以靠「恢复购买」找回（走的是商店账号，不是匿名 ID）。
   > **对外不要承诺「一次购买，双端通用」。**
5. **Offerings**：建 `default`，加一个 `$rc_lifetime` 包，指向商品
6. **API Keys**：记下两个 **public SDK key**（`appl_…` / `goog_…`）

   ⚠️ **secret key 永远不进客户端。** public key 可以进仓库，但统一放一处配置对象
   （参照 `analytics/AnalyticsConfig`），别散落两端。

---

## 8. 退款通知（别跳过）

没有这一步产品不会崩，但会出现一个很难查的现象：**用户退款了，App 里仍显示「已解锁」**，
直到他下次打开 app 触发同步。官方文档对一次性商品明确写了这个后果。

Glim 对撤销比一般 app 敏感：**桌面小组件的权益门**（`widgetSnapshotFor`）在未解锁时会把共享容器
整个清空 —— 收不到退款通知，退款用户的桌面上会一直停着购买期间的数据。

### 8.1 Google Play（Pub/Sub 实时开发者通知）

1. 确认服务账号所在的 Cloud 项目已启用 **Pub/Sub**
2. **RevenueCat → Google Play App Settings → Connect to Google**：选现有 topic 或让它新建，复制 topic 名
3. **Play Console → Monetize → Monetization setup**：粘贴 topic 名，
   **Notification content 选「Subscriptions, voided purchases, and all one-time products」**

   ⚠️ 只勾订阅 **收不到一次性商品的退款** —— 我们只有一次性商品。
4. 点 **Send test notification**，回 RevenueCat 看到 **Last received** 有新时间戳才算通

**三个已知坑**（均来自官方 troubleshooting）：

- 服务凭据创建后**不满 36 小时**就去连，会报凭据错误（同 §3 的等待窗口）
- 测试通知失败时，可能要把 `google-play-developer-notifications@system.gserviceaccount.com`
  以 **Pub/Sub Publisher** 角色加到该 topic
- Cloud 项目开了 **Domain Restricted Sharing** 时连接会报 server error

### 8.2 Apple（App Store Server Notifications）

**ASC → 你的 App → App Information → App Store Server Notifications**，
把 RevenueCat 给的 URL 填进 **Production** 与 **Sandbox** 两个槽（两个都要）。

> RevenueCat 对 Apple 这侧的措辞是「不强制、但强烈建议」。
> 对我们而言它决定退款多久反映到权益上，**按必做处理**。

---

## 9. 沙盒验证

### 9.0 先在模拟器上跑通（不需要沙盒账号）

仓库里有 `iosApp/Glim.storekit`，已接在共享 scheme 的 Run 动作上：
**Xcode 直接运行就会走本地 StoreKit 配置**，模拟器上即可完成一次「假购买」。

它验不了服务端（RevenueCat、收据、退款通知都不经过），但能在动用沙盒账号之前
把**代码接线**的问题挤干净：商品 ID 拼错、权益名对不上、购买回调没处理，都会在这里现形。
商品 ID 与代码的一致性由 `tools/check_billing_ids.py` 在 CI 上守着（见 `domain/pro/BillingIds.kt`）。

### 9.1 怎么进沙盒

| 端 | 做法 |
| :--- | :--- |
| iOS | ASC → Users and Access → **Sandbox** 建测试账号。**在 设置 → App Store → 沙盒账户 里登录**，不是在 App Store 里登录。别用自己的真实 Apple ID 买 |
| Android | Play Console → **License testing** 加测试账号；该账号还必须是**测试轨道的测试人员**，且安装的包来自轨道 —— 直接 sideload 的包查不到商品 |

### 9.2 必测六条

1. **购买成功** → `glim_plus` 立刻生效；杀进程重开仍然生效
2. **恢复购买**（同一端换机 / 重装）→ 入口必须常驻可见（Apple Guideline 3.1.1 硬要求）
3. **用户取消购买 ≠ 失败** → 不弹错误提示
4. **未购买时专注主流程完全不受影响** → 氛围落回「跟随昼夜」、拍立得基础版式仍免费可分享
5. **退款后权益真的撤销**（依赖 §8）→ 氛围落回「跟随昼夜」、日记卡落回经典版式并重新盖上落款、
   **桌面小组件变回锁定态且不再显示任何真实数据**
6. **跨端不要误报** → iOS 买过之后在 Android 上应显示未解锁（这是 v1.1 的预期行为，不是 bug），
   提示文案不能说「你已购买，请恢复」

> 第 5 条里 Apple 沙盒的退款要在 ASC 的沙盒用户管理里手动触发，真机上没有入口。
> 具体点法等 T2 接完补进来 —— 现在写等于猜。

---

## 10. 配完交回给开发的四样东西

T2 开工只需要这四个值，其余都在后台里：

1. iOS public SDK key（`appl_…`）
2. Android public SDK key（`goog_…`）
3. 确认 Entitlement ID = `glim_plus`
4. 确认商品 ID = `glim_plus_lifetime`（两端一致）

之后代码侧按《A-5》§六 接；**沙盒六条全过之后，`FeatureFlags.PRO_ENABLED` 才置 true** ——
购买通道没通就露出入口，等于一扇推不开的门（Guideline 2.1）。

---

## 11. 坑表

| 坑 | 说明 |
| :--- | :--- |
| 商品过审前 SDK 查不到 | Offering 为空不是代码 bug，先看商店后台状态 |
| Play 凭据 36 小时 | 见 §3，提前配；§8 也卡这个窗口 |
| 税务 / 银行未结清 | 商品永远查不到（已闭环，但换主体会重来一遍） |
| 商品类型选成订阅 | **不可改**，只能换新 ID 重建 |
| 两端 ID 不一致 | 能跑，但要写映射表，没必要 |
| **以为挂齐商品就能跨端** | 匿名 ID 平台绑定，跨端要等 v1.2 账号。见 §7.4 |
| **Play 通知只勾了订阅** | 一次性商品的退款收不到。见 §8.1 |
| **带 Widget 的构建签不出来** | CI 用 `CODE_SIGNING_ALLOWED=NO`，**永远不会提醒你**。2026-10-21 实测的根因不是 App Groups，而是 `GlimWidget` 没引用 `Config.xcconfig` → `$(TEAM_ID)` 为空。已修并加了静态检查（`tools/check_xcode_signing.py`）；动过 target/签名/版本号就在本地真归档一次 |
| `PRO_ENABLED` 提前打开 | 沙盒六条全过之后才置 true |
| 审核截图用了占位价 | 价格与商店不一致会引起质疑，T2 接通后用真实价格重拍 |
| **没传过含 BILLING 的包就去 Play 建商品** | 商品页根本不让建。见 §6 开头 |

### 11.1 付费墙是空的 —— 先看 app 自己的诊断

「连不上 RevenueCat / 看不到 offering」的原因有五六种，症状完全一样：价格空、按钮灰。
T2 因此在代码里加了一层体检（`domain/pro/StoreDiagnosis.kt`），**它会直接说断在哪一环**：

| `StoreDiagnosis` | 含义 | 去哪修 |
| :--- | :--- | :--- |
| `NOT_CONFIGURED` | key 为空或前缀不对（两端粘反了） | 本文 §10 的 key；`PurchasesConfig` |
| `NO_OFFERINGS` | 后台一个 offering 都没有 | §7 |
| `OFFERING_MISSING` | 有别的 offering，没有 `default` | §7 |
| `PACKAGE_MISSING` | offering 里没有 `$rc_lifetime`，或 package 没挂商品 | §7 |
| `PRODUCT_ID_MISMATCH` | package 挂的商品不是 `glim_plus_lifetime` | §2 |
| `PRODUCT_UNAVAILABLE` | 商店侧查不到商品（ASC 未过审 / Play 未 Active） | §4、§6 |
| `CREDENTIALS` | Play 服务账号未满 36 小时，或 ASC 内购密钥没传 | §3、§5 |
| `NETWORK` / `STORE_PROBLEM` | 与配置无关，重试 | — |

前五种 `isConfigIssue` 为 true —— **这类重试一万次也不会好**，必须回后台改。

---

## 12. 随 v1.1 一起要改的合规项

配置之外、但同属「这版开始卖东西」的一揽子：

- [x] `iosApp/iosApp/PrivacyInfo.xcprivacy` 补购买相关的数据类型声明
      （2026-10-21：`NSPrivacyCollectedDataTypePurchaseHistory`，值与 RevenueCat 上游清单一致。
      必须写在我们自己的清单里 —— SDK 那份随 SPM 分发的清单不会跟着 Kotlin 静态 framework 进包）
- [ ] Play 数据安全表同步更新
- [x] 《提审文案》里「含内购：**否**」翻面（2026-10-21）
- [x] ASC 的 App ID 启用 **App Groups** 并重建 provisioning profile（Widget 必需）
      2026-10-21 本地归档通过，签出的 `GlimWidget.appex` 里确实带着 `group.com.chaozheng.glim` ——
      **开发**描述文件已支持。分发描述文件待首次正式归档上传时确认
- [ ] 商店中文 localization 提交（10-17 拍板时仍未提交）

---

## 13. 配置核对清单

全部打勾再交给开发：

- [ ] 服务账号 JSON 已传 RevenueCat，且**已过 36 小时**（或 `Check credentials` 已通过）
- [ ] Play 权限四项勾在 **Account permissions**，邀请邮箱 = JSON 的 `client_email`
- [ ] RC 的 `Can read the Google Play in-app product catalog` 已变绿（另两条订阅检查红属预期）
- [ ] ASC 商品 = Non-Consumable，ID = `glim_plus_lifetime`，中英本地化各一套且显示名 ≠ 描述
- [ ] ASC 商品已到 Ready to Submit 并提交审核
- [ ] `.p8` + Issuer ID 已传，RevenueCat 显示 valid
- [ ] Play 商品已 Active
- [ ] RevenueCat：两个 app、两个商品、entitlement `glim_plus` 挂齐两端、offering `default` + `$rc_lifetime`
- [ ] Pub/Sub topic 已连，Play 侧选了「包含 all one-time products」，测试通知已收到
- [ ] Apple Server Notifications 的 Production 与 Sandbox 两个 URL 都填了
- [ ] 两个 public key 已交给开发；secret key 没有出现在任何代码或聊天记录里

---

## 14. 来源（2026-10-20 核实）

- [In-App Purchase Key Configuration — RevenueCat](https://www.revenuecat.com/docs/service-credentials/itunesconnect-app-specific-shared-secret/in-app-purchase-key-configuration)
- [Google Play 服务凭据 — RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials)
- [Play 服务凭据排障 — RevenueCat](https://www.revenuecat.com/docs/service-credentials/creating-play-service-credentials/troubleshooting)
- [Google 实时开发者通知 — RevenueCat](https://www.revenuecat.com/docs/platform-resources/server-notifications/google-server-notifications)
- [平台服务器通知总览 — RevenueCat](https://www.revenuecat.com/docs/platform-resources/server-notifications)
- [识别用户（匿名 ID 的限制）— RevenueCat](https://www.revenuecat.com/docs/customers/identifying-customers)
- [创建一次性商品 — Google](https://developer.android.com/guide/playpoints/create-products-one-time)

---

## 15. 修订记录

- **2026-10-22（v2.1）**：补 §3 的凭证排障 —— 官方四项账号级权限（原写「两项」不全）、`client_email` 核对、`Check credentials` 手动重跑、改商品描述刷新授权的官方加速技巧、服务账号被自动禁用的坑，以及「只有 INAPP 时两条订阅检查红属预期」的判定口径。同步进《[v1.1 沙盒验收清单](../04-发布与运维/v1.1-沙盒验收清单.md)》§0.1。
- **2026-10-20（v2.0）**：全文重写为可以从头走到尾的完整指南。相对初版：
  - 新增 §1 时间表（两处等待决定顺序）、§8 退款通知（初版整节缺失）、
    §12 合规项、§13 核对清单
  - 修正 §7.4 的跨端表述 —— 初版暗示「挂齐商品就能跨端」，实际匿名 ID 平台绑定
  - 价格更新为 10-21 拍板的单一价 $6.99 / ¥28 / SGD 7.98（取消早鸟与原价两档）
  - Play 权限写成确切条目；沙盒必测由四条扩到六条（补退款撤销、跨端不误报）
- **2026-10-08（v1.0）**：初版，对应待办 A-3。
