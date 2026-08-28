# Glim Focus · 官网 (glim-app.online)

静态落地页 + 一个 Cloudflare Pages Function（预注册邮箱收集）。
无构建步骤，`web/` 目录即可直接部署。

## 结构

```
web/
├─ index.html                 中英双语单页（语言按浏览器首选自动选择，可手动切换并记忆）
├─ _headers                   安全响应头 + 静态资源缓存策略
├─ assets/                    图片（1.2MB，含两张真机截图）
└─ functions/api/subscribe.js  POST /api/subscribe → 写入 KV
```

## 部署（Cloudflare Pages）

域名的 Name Server 已经指向 Cloudflare（`candy/fred.ns.cloudflare.com`），
所以在 Pages 绑定自定义域时 DNS 会自动配好，无需手工加记录。

1. **创建 KV namespace**
   Workers & Pages → KV → Create namespace，命名 `glim-subscribers`。

2. **创建 Pages 项目**
   连接本仓库 → 构建配置：
   - Framework preset: `None`
   - Build command: 留空
   - Build output directory: `web`

3. **绑定 KV**
   项目 Settings → Functions → KV namespace bindings
   - Variable name: `SUBSCRIBERS`（必须是这个名字）
   - KV namespace: `glim-subscribers`

   > 未绑定时 `/api/subscribe` 返回 503，页面其余部分正常，只是订阅会提示"稍后再试"。

4. **绑定自定义域**
   项目 → Custom domains → 添加 `glim-app.online` 与 `www.glim-app.online`。

## 导出订阅名单

```bash
npx wrangler kv key list --namespace-id <KV_ID> --prefix sub:
```

或在 Dashboard 的 KV 界面直接浏览。每条记录形如：

```json
{ "email": "a@b.com", "lang": "zh-CN", "at": "2026-08-28T...", "ipHash": "3f2a..." }
```

`ipHash` 是来源 IP 的 SHA-256 前 16 位，仅用于粗略防刷，不可反解、不用于追踪。

## 本地预览

```bash
python3 -m http.server 8788 --directory web
```

静态部分可直接看；`/api/subscribe` 需要 `npx wrangler pages dev web` 才能跑通。

## 待办

- [ ] 上线后把"即将登陆"改成真实商店徽章与链接
- [ ] 隐私政策与用户协议页（提审前必需，可复用本页样式）
- [ ] `hello@glim-app.online` 邮箱转发（Cloudflare Email Routing，免费）
