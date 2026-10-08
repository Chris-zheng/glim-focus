# 小红书 P3 · 句子卡出图

两套版式，**二选一**：

| 文件 | 版式 | 说明 |
| :--- | :--- | :--- |
| `art1.html` / `art2.html` | **插画版（推荐）** | artwork 成稿浮在宣纸上（边缘羽化）+ 下方落字。封面停留率更高 |
| `card1.html` / `card2.html` | 纯文字版 | 只有句子，符合 P3「纯观点」的原始设定，且**不需要 AI 声明** |

> ⚠️ **用插画版就必须勾选「内容含 AI 生成」声明**（《最终宣发文案》§一-2：含 AI 优化插画的帖子都要勾）。纯文字版不需要。

## 出图

```bash
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" \
  --headless --disable-gpu --hide-scrollbars --force-device-scale-factor=1 \
  --window-size=1080,1440 --screenshot=art1.png --virtual-time-budget=4000 \
  "file://$PWD/art1.html"
```

输出 1080×1440（3:4）。PNG 不入库，改字后重渲即可。

## 版式来源

配色取自 `artwork/store/compose_store_images.py`：纸 `#FAF4EC`、墨 `#3A322C`、金线 `#C98B3F`；
正文用 app 同款霞鹜文楷（`shared/src/commonMain/composeResources/font/lxgw_wenkai_regular.ttf`），
保证商店页、app 内与社媒是同一副嗓子。

## 引用纪律

卡片上的猫的原句**只能用《最终宣发文案》§2.2 表里的句子**。
本次两张用的是「你走后它睡了三觉。」——已逐字核对 `strings.xml`（`welcome_1_a`）。
初稿里用过「窗台的位置它没让。」，因不在 §2.2 表内已替换。
