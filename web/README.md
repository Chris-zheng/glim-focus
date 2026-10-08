# Glim Focus · 官网 (glim-app.online)

静态落地页 + 一个 Worker（域名规范化、/dl 下载分流、/api/status 上架开关）。无构建步骤。

采用 **Workers Static Assets** 模式（`wrangler deploy`），不是 Pages。
Cloudflare 现在的「Create application」流程走的就是这条路。

## 结构

```
wrangler.jsonc            部署配置（仓库根目录）
web/
├─ public/                ← 静态资源目录（assets 绑定指向这里）
│  ├─ index.html          中英双语单页
│  ├─ privacy.html        隐私政策（提审必填 URL）
│  ├─ support.html        支持页（提审必填 URL）
│  ├─ words.html          「它写过的话」—— 由脚本生成，**不要手改**
│  ├─ _headers            安全响应头 + 缓存策略
│  └─ assets/             图片 1.2MB（含两张真机截图）
├─ tools/gen_words_page.py  文案池 → words.html 的生成脚本
├─ worker/index.js        只处理 /api/* 与 /dl/*，其余交回静态资源
└─ README.md              本文件（在 public/ 之外，不会被公开访问）
```

### 上架状态只有一个开关

`worker/index.js` 顶部的 `const LIVE = { ios, android }` 是**全站唯一**的上架开关：

| 谁读它 | 效果 |
| :--- | :--- |
| `/dl`、`/dl/ios`、`/dl/android` | 已上架 → 302 到商店；未上架 → 302 回官网 |
| `/api/status` | 返回 `{"ios":bool,"android":bool}`，供首页脚本用 |

首页（`index.html`）加载后读 `/api/status`，据此切换首屏状态行、下载区文案、
结尾 CTA 与两张商店卡的措辞，并把已上架那一端的按钮 href 换成真实商店地址。
**所以上架当天不需要改任何 HTML，只翻 `LIVE` 再 `npx wrangler deploy`**；
单端先上线（`ios: true` / `android: false`）也是支持的。
详见《Glim Focus · 首发日程表 v1》§五。

### /words（「它写过的话」）

把 app 里那只猫会写的句子全部摊开放在网页上：可被搜索引擎索引，
也是小红书/媒体可以直接引用的一页 —— 别人没有的东西值得有一个可链接的地址。

**内容由脚本从 app 的文案池生成，不要手改 HTML**：

```bash
python web/tools/gen_words_page.py      # 读 DiaryTemplates.kt + LetterGenerator.kt → public/words.html
```

改了日记/灯下信文案之后重跑一次，页面就跟着更新（只收录不含 `{槽位}` 的整句，
带 `{时长}{意图}` 的模板不会出现在页面上）。

## 部署

```bash
npx wrangler deploy
```

首次会要求浏览器登录授权。部署后得到 `glim-app.<账号>.workers.dev`，
确认无误再去 Dashboard 绑定自定义域。

若用 Dashboard 的 Git 集成：
- Deploy command: `npx wrangler deploy`
- Build command: 留空
- 不需要设置 build output directory —— 静态目录由 `wrangler.jsonc` 声明

## 绑定自定义域

域名 NS 已指向 Cloudflare（`candy/fred.ns.cloudflare.com`），
在 Worker → Settings → Domains & Routes 添加 `glim-app.online` 与
`www.glim-app.online`，DNS 记录会自动创建。

> **当前状态（2026-09 实测）**：
> - `glim-app.online` ✅ 已绑定（A 记录指向 Cloudflare：172.67.211.59 / 104.21.45.78）
> - `www.glim-app.online` ❌ **尚未绑定**（无 DNS 记录，访问报 ConnectException）
>
> worker/index.js 里的 `www → 根域 301` 重定向逻辑**只在 www 也绑定到本 Worker 后才生效** ——
> 请求得先能到达 Worker 才会命中 `REDIRECT_HOSTS`。
> 补齐方式：Worker → Settings → Domains & Routes → **Add → Custom Domain** →
> 填 `www.glim-app.online`（Cloudflare 自动建 DNS 与证书，几秒生效）。
> 补齐后验证：`curl -I https://www.glim-app.online/` 应返回 `301` 且 Location 指向根域。
>
> 不绑定的影响：用户访问 `www.` 前缀会 DNS 失败（而不是被跳到根域）。
> 只要对外只宣传 `glim-app.online`，不影响上架与提审。

## 邮箱订阅（已下线）

页面在 2026-09 首发前移除了邮箱收集：两处表单、`/api/subscribe`、
以及 `wrangler.jsonc` 里的 `SUBSCRIBERS` 绑定都已删掉。

**但 KV namespace 本身保留着**（id `817b9e70e05f485a861367fb4fcdc035`）。
里面是上架前留过邮箱的人 —— 官网当时写的是「上线那天我们通知你一次」，
那封信发出去之前，这份名单不能丢。

## 导出订阅名单

绑定已经撤掉，所以按 namespace-id 读：

```bash
python web/tools/export_subscribers.py            # 打印 BCC 用的一行
python web/tools/export_subscribers.py --csv out.csv
```

每条记录形如：

```json
{ "email": "a@b.com", "lang": "zh-CN", "at": "2026-08-28T...", "ipHash": "3f2a..." }
```

`ipHash` 是来源 IP 的 SHA-256 前 16 位，仅用于粗略防刷，不可反解、不用于追踪。

## 本地预览

```bash
npx wrangler dev
```

静态与 `/api/*` 都能跑通。只看静态部分也可以：

```bash
python3 -m http.server 8788 --directory web/public
```

## 待办

- [x] 上线后把「即将登陆」改成真实商店徽章与链接（2026-09-21：6 对文案已翻为「已上线」；
      桌面端按钮 href 由 JS 换成真实商店地址，其余场合经 `/dl/<平台>` 由 Worker 302 到商店）
- [ ] 隐私政策与用户协议页（提审前必需，可复用本页样式）
- [ ] `hello@glim-app.online` 邮箱转发（Cloudflare Email Routing，免费）
