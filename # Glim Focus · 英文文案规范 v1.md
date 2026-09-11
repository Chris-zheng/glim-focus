# Glim Focus · 英文文案规范 v1

> 2026-09-11 · 写新英文串、审校旧串时对照本文
> 规则来自实际踩过的坑，不是通用写作建议

---

## 〇、首要原则：英文不是中文的翻译

**英文版是独立写的一份文案，不是中文的对照译文。**

允许（而且鼓励）：

- 换一种说法表达同一个意思
- 句子拆开或合并，中文一句可以对英文两句
- 中文的解释性从句在英文里删掉 —— 英文习惯让产品自己说话
- 用中文没有的英文惯用语（`isn't going anywhere`、`nothing else does it`、`tomorrow is fine`）

唯一必须守住的是**语气与承诺**：安静、白描、不惊叹、不劝勉、不用愧疚感。
用词可以自由，立场不能变。

### 举例（2026-09-11 实改）

| | 中文 | 照译（旧） | 英文自主写法（新） |
| :--- | :--- | :--- | :--- |
| 引导① | 它睡着了，正在等你来。你放下手机，安安静静陪它一会儿——你给的每分每秒，它都会记得。 | It's asleep, waiting for you. Put your phone down and stay quietly with it — it remembers every minute you give it. | It's asleep, and it isn't going anywhere. Put your phone down and sit with it a while — it keeps whatever time you give it. |
| 引导② | 就五分钟。你专心的时候，它会悄悄长大一点——这段时光，会变成它记住你的模样。 | Just five minutes. While you focus, it grows a little — and that's how it comes to know you. | Five minutes is enough. It grows a little each time you stay — nothing else grows it. |
| 启动 | 它刚刚来到你身边 | It's just arrived | It's new here |

第二条顺带把「不卖进度」的立场编进了句子里（`nothing else grows it`），
这是照译做不到的 —— 照译只会搬运字面。

---

## 一、必须遵守的硬规则

### R1 · 单复数必须分写，禁止 `(s)`

中文没有复数变化，直译必然写出 `1 sessions`、`Focus 1 more times`、`1 day(s) left`。

用 Compose Resources 的 plurals，英文写 `one` / `other`，中文只写 `other`：

```xml
<plurals name="stats_sessions">
    <item quantity="one">%1$d session</item>
    <item quantity="other">%1$d sessions</item>
</plurals>
```

调用时注意签名 `pluralStringResource(res, quantity, vararg formatArgs)` ——
**quantity 不会自动充当格式参数**，要用到 `%1$d` 就得把实参写两遍：

```kotlin
pluralStringResource(Res.plurals.stats_sessions, count, count)
```

单数句可以完全不带占位符（`Focus once more…`），多余实参会被忽略。

### R2 · 槽位不能当动词宾语

英文 `intentName()` 返回 `studying` / `reading` / `coding` / `creating`（动名词）
与 `deep work` / `meditation` / `focusing`（名词短语）。混在一起，
所以下面这些写法必然对一半错一半：

| ❌ | 会变成 |
| :--- | :--- |
| `while doing {intent}` | while doing **studying** |
| `While you did {intent}` | While you did **reading** |
| `you were {intent}` | you were **deep work** |

安全的位置只有名词位：`{duration} of {intent}`、`on {intent}`、
`{intent} until {endTime}`、`Afternoon {intent}, …`。
拿不准就把槽位删掉，用一句不带意图的话。

### R3 · 拼接串必须实测拼出来读一遍

`echo_prefix` + `echo_meditation` 曾经拼出
`It remembers: it remembers how still you can be`。
两段各自都对，合起来是重复 —— 只看单条永远发现不了。

**凡是代码里做字符串相加的，改完必须把成品打印出来看。**

> **中文侧同一处也犯过同一个错**（2026-09-11 修）：`echo_prefix`「它还记得，」+
> `echo_meditation`「它记得你静下来的样子」→「它还记得，**它记得**你静下来的样子」。
> 英文修完后中文仍带着这个重复 —— 说明**这条规则与语言无关**，改拼接串时中英都要拼一遍。
> 修法：删掉片段开头与 prefix 重复的「它记得」，只留「你静下来的样子」。

### R4 · 不用逗号串独立分句

中文的逗号可以连接独立分句，英文不行（comma splice）。

> ❌ Focus records live only on your own phone, no account required, diary content is never uploaded.
> ✅ Focus records live only on your phone. No account required. Your diary is never uploaded.

### R5 · 不用悬垂分词 / 悬垂修饰

> ❌ It stays with you, breathing
> ❌ Available in English and Chinese, following your system language.
> ✅ Available in English and Chinese; it follows your system language.

### R6 · 不堆抽象名词

中文爱用「把 A 变成 B」的抽象结构，英文偏爱具体动词。

> ❌ turning time into gentle company
> ✅ It sits with you while the time passes

---

## 二、直译陷阱清单（见到就停）

| 中文 | 直译（不地道） | 改法 |
| :--- | :--- | :--- |
| 初次见面 | First time meeting. | You two haven't met yet. |
| 成就（页面标题） | Achievement | Achievements（英文分区标题用复数） |
| 正计时 | Count-up | Stopwatch |
| 隐形微光模式 | Hidden glow mode | Glow only |
| 安安静静陪它 | stay quietly with it | sit with it a while |
| 温柔的陪伴 | gentle company | （拆成动词句） |

---

## 三、语气

- 短句。一个句子一个意思。
- 不用感叹号。（`You did it!` 已删）
- 破折号克制 —— 一句最多一个。
- 猫用 `it`，不用 `he/she`。
- 不劝勉、不安抚过度：`It's okay to pause` 可以，`Don't give up!` 不行。
- 允许干一点的英式幽默：`It rained once this week. Loud.`

拼写取**英式**（`watercolour`、`analyse`），全局统一，不要混。

---

## 四、提交前检查

1. 新增或改动英文串，跑 `./gradlew :shared:iosSimulatorArm64Test`
   —— `EnglishCopyTest` 会拦下 R2 和 `(s)` 写法
2. 带数字的串，问一句「n=1 时读作什么」
3. 代码里拼接的串，打印成品读一遍（R3）
4. 中英键数与占位符必须一致：

```bash
python3 - <<'EOF'
import io, re
def load(p):
    s = io.open(p, encoding="utf-8").read()
    return dict(re.findall(r'<string name="([^"]+)">(.*?)</string>', s, re.S))
zh = load("shared/src/commonMain/composeResources/values/strings.xml")
en = load("shared/src/commonMain/composeResources/values-en/strings.xml")
print("仅中文:", set(zh) - set(en), "仅英文:", set(en) - set(zh))
for k in set(zh) & set(en):
    a, b = sorted(re.findall(r"%\d+\$[sd]", zh[k])), sorted(re.findall(r"%\d+\$[sd]", en[k]))
    if a != b: print("占位符不一致:", k, a, b)
EOF
```

---

## 五、已自动化的部分

`shared/src/commonTest/.../EnglishCopyTest.kt`

| 测试 | 拦截 |
| :--- | :--- |
| 英文模板不能把 intent 当动词宾语用 | R2 |
| 英文模板里不出现回避单复数的括号写法 | R1 的 `(s)` 形式 |

R1 的 plurals、R3 的拼接、R4~R6 目前**靠人看**，写的时候对照本文。
