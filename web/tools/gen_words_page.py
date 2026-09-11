# -*- coding: utf-8 -*-
"""从 app 的文案池生成 glim-app.online/words 页面（「它写过的话」）。

为什么用生成而不是手写一份：
页面开头就说「这些是它写下的话」，而真正写下这些话的是
`shared/.../domain/diary/DiaryTemplates.kt` 与 `LetterGenerator.kt`。
手抄一遍，将来改文案时两边就会不一致 —— 一个说真话的页面比一个好看的页面重要。

只收录**不含槽位**（没有 `{}`）的整句：带 `{时长}{意图}` 的模板直接放进页面
会像坏掉一样。

用法：
    python web/tools/gen_words_page.py            # → web/public/words.html
"""
import io, os, re, html

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
DIARY = os.path.join(ROOT, "shared/src/commonMain/kotlin/com/chaozheng/glim/domain/diary/DiaryTemplates.kt")
LETTER = os.path.join(ROOT, "shared/src/commonMain/kotlin/com/chaozheng/glim/domain/diary/LetterGenerator.kt")
OUT = os.path.join(ROOT, "web/public/words.html")

# 页面小标题： (中文, English)
TITLES = {
    "period": ("它写下的日常", "What it writes about the day"),
    "record_long": ("最久的那一次", "The longest one yet"),
    "interrupted": ("你中途走开", "You walked away"),
    "incomplete": ("差一点的那次", "The almost"),
    "first": ("第一次", "The first time"),
    "greeting": ("灯下信 · 开头", "Letters · openings"),
    "close": ("灯下信 · 结尾", "Letters · closings"),
    "idle": ("灯下信 · 闲笔", "Letters · idle notes"),
    "coda": ("补一句", "An afterthought"),
}


def strip_comments(src):
    src = re.sub(r"/\*.*?\*/", "", src, flags=re.S)
    out = []
    for line in src.split("\n"):
        i = line.find("//")
        out.append(line[:i] if i >= 0 else line)
    return "\n".join(out)


def block_end(src, open_paren_idx):
    """从 '(' 出发做括号配平，字符串内容直接跳过。返回闭合括号下标。"""
    depth, i = 0, open_paren_idx
    while i < len(src):
        c = src[i]
        if c == '"':
            j = i + 1
            while j < len(src):
                if src[j] == "\\":
                    j += 2
                    continue
                if src[j] == '"':
                    break
                j += 1
            i = j + 1
            continue
        if c == "(":
            depth += 1
        elif c == ")":
            depth -= 1
            if depth == 0:
                return i
        i += 1
    raise ValueError("unbalanced parentheses")


def strings_in(body):
    out = []
    for m in re.finditer(r'"((?:[^"\\]|\\.)*)"', body):
        s = m.group(1).replace('\\"', '"')
        if "{" in s or "}" in s:   # 带槽位的模板不在页面上出现
            continue
        if s.strip():
            out.append(s)
    return out


def parse_maps(src):
    """`val X: Map<String, List<String>> = mapOf("k" to listOf(...), ...)` → {X: {k: [句子]}}"""
    maps = {}
    for m in re.finditer(r"val (\w+)\s*:\s*Map<String,\s*List<String>>\s*=\s*mapOf\(", src):
        name, open_idx = m.group(1), m.end() - 1
        body = src[open_idx + 1:block_end(src, open_idx)]
        d = {}
        for km in re.finditer(r'"(\w+)"\s*to\s*listOf\(', body):
            key = km.group(1)
            inner = body[km.end() - 1:]
            inner = inner[:block_end(inner, 0)]
            d.setdefault(key, []).extend(strings_in(inner))
        maps[name] = d
    return maps


def parse_lists(src):
    """`val X = listOf(...)` → {X: [句子]}（只取 mapOf 之外的顶层列表）"""
    lists = {}
    for m in re.finditer(r"val (\w+)\s*=\s*listOf\(", src):
        open_idx = m.end() - 1
        body = src[open_idx + 1:block_end(src, open_idx)]
        lists[m.group(1)] = strings_in(body)
    return lists


DIARY_SRC = strip_comments(io.open(DIARY, encoding="utf-8").read())
LETTER_SRC = strip_comments(io.open(LETTER, encoding="utf-8").read())

DM = parse_maps(DIARY_SRC)          # zh / en / zhCoda / enCoda
LL = parse_lists(LETTER_SRC)        # zhGreeting / enGreeting / zhClose / enClose / zhIdle / enIdle


def pair(zh_map, en_map, key):
    """按 key 取中英两组，长度不等时各自保留（宁可单语也不要丢句）"""
    return list(zip(zh_map.get(key, []), en_map.get(key, [])))


def untaken(zh_map, en_map, key):
    """某一侧多出来的句子，补在末尾"""
    z, e = zh_map.get(key, []), en_map.get(key, [])
    n = min(len(z), len(e))
    return [(s, "") for s in z[n:]] + [("", s) for s in e[n:]]


def period_lines(cat):
    rows = pair(DM["zh"], DM["en"], cat) + untaken(DM["zh"], DM["en"], cat)
    rows += pair(DM["zhCoda"], DM["enCoda"], cat) + untaken(DM["zhCoda"], DM["enCoda"], cat)
    return rows


def merged_lines(keys, zh_map, en_map):
    rows = []
    for k in keys:
        rows += pair(zh_map, en_map, k) + untaken(zh_map, en_map, k)
    return rows


def letter_pairs(zh_list, en_list):
    n = min(len(LL[zh_list]), len(LL[en_list]))
    rows = list(zip(LL[zh_list][:n], LL[en_list][:n]))
    rows += [(s, "") for s in LL[zh_list][n:]] + [("", s) for s in LL[en_list][n:]]
    return rows


def section(title, lines):
    if not lines:
        return ""
    items = []
    for zh, en in lines:
        if not zh:
            zh, en = en, en          # 只有一侧时两边都显示，不出现空行
        elif not en:
            en = zh
        items.append(
            '      <p class="q"><span data-zh>%s</span><span data-en>%s</span></p>'
            % (html.escape(zh), html.escape(en))
        )
    return """
  <section class="grp">
    <h2><span data-zh>%s</span><span data-en>%s</span></h2>
    <p class="cnt"><span data-zh>%d 句</span><span data-en>%d lines</span></p>
    <div class="qs">
%s
    </div>
  </section>
""" % (title[0], title[1], len(items), len(items), "\n".join(items))


def main():
    parts = []
    total = 0
    for cat_key, cat_title in (
        ("morning", ("清晨", "Morning")),
        ("afternoon", ("午后", "Afternoon")),
        ("evening", ("傍晚", "Evening")),
        ("night", ("深夜", "Late night")),
    ):
        lines = period_lines(cat_key)
        total += len(lines)
        parts.append(section(cat_title, lines))

    for key, tkey in (
        ("record_long", "record_long"),
        ("interrupted", "interrupted"),
        ("incomplete", "incomplete"),
    ):
        lines = pair(DM["zh"], DM["en"], key) + untaken(DM["zh"], DM["en"], key)
        lines += pair(DM["zhCoda"], DM["enCoda"], key) + untaken(DM["zhCoda"], DM["enCoda"], key)
        total += len(lines)
        parts.append(section(TITLES[tkey], lines))

    firsts = merged_lines(
        ["first_study", "first_deep_work", "first_reading", "first_coding", "first_creative", "first_meditation"],
        DM["zh"], DM["en"],
    )
    total += len(firsts)
    parts.append(section(TITLES["first"], firsts))

    for zh_list, en_list, tkey in (
        ("zhGreeting", "enGreeting", "greeting"),
        ("zhClose", "enClose", "close"),
        ("zhIdle", "enIdle", "idle"),
    ):
        lines = letter_pairs(zh_list, en_list)
        total += len(lines)
        parts.append(section(TITLES[tkey], lines))

    io.open(OUT, "w", encoding="utf-8").write(PAGE % (total, total, total, "".join(parts)))
    print("wrote %s · %d 句 · 分组 %d" % (OUT, total, len([p for p in parts if p])))
    for name, d in (("DiaryTemplates", DM), ("LetterGenerator", LL)):
        for k, v in d.items():
            print("  %-16s %-12s %d" % (name, k, len(v)))


PAGE = u"""<!doctype html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>它写过的话 · The things it wrote down · Glim Focus</title>
<meta name="description" content="Glim Focus 里那只猫写完每一次专注后会写下的话，共 %d 句。 / The lines the cat in Glim Focus writes after each session.">
<link rel="icon" href="assets/logo.jpg">
<style>
  :root{
    --paper:#F7F1E8;--paper-2:#FCF8F2;--ink:#3A3630;--ink-sub:#6E6659;--ink-faint:#9A9184;
    --cream-orange-deep:#C98A3C;--rule:#E5DBCB;
    --f-display:"Fraunces","Noto Serif SC",Georgia,serif;
    --f-body:"Noto Serif SC","Fraunces",Georgia,serif;
  }
  *{box-sizing:border-box}
  body{
    margin:0;background:var(--paper);color:var(--ink);
    font-family:var(--f-body);font-size:17px;line-height:1.9;-webkit-font-smoothing:antialiased;
  }
  a{color:var(--cream-orange-deep);text-underline-offset:3px}
  .wrap{max-width:760px;margin:0 auto;padding:0 26px}
  .langbar{position:absolute;top:0;right:0;padding:22px 26px}
  .langbtn{
    background:rgba(252,248,242,.7);border:1px solid var(--rule);color:var(--ink-sub);
    font-family:var(--f-body);font-size:13px;padding:6px 14px;border-radius:999px;cursor:pointer;
  }
  .langbtn:hover{color:var(--ink)}
  header{padding:clamp(72px,10vh,110px) 0 20px}
  .eyebrow{font-size:12.5px;letter-spacing:.2em;text-transform:uppercase;color:var(--cream-orange-deep);margin:0 0 14px}
  h1{font-family:var(--f-display);font-weight:600;font-size:clamp(1.8rem,4.6vw,2.6rem);line-height:1.3;margin:0 0 8px}
  .updated{font-size:13px;color:var(--ink-faint);margin:0 0 8px}
  .lede{color:var(--ink-sub);margin:.8em 0 0}
  main{padding-bottom:70px}
  h2{font-family:var(--f-display);font-weight:600;font-size:1.25rem;margin:2.4em 0 .2em}
  .cnt{font-size:12.5px;color:var(--ink-faint);margin:0 0 .9em;letter-spacing:.05em}
  .q{margin:.55em 0;padding:0 0 0 15px;border-left:2px solid var(--rule);color:var(--ink)}
  .q:hover{border-left-color:var(--cream-orange-deep)}
  .back{display:inline-block;margin-top:2.8em;font-size:14px}
  footer{border-top:1px solid var(--rule);padding:30px 0 46px;font-size:13px;color:var(--ink-faint)}
  [data-en]{display:none}
  html[lang="en"] [data-zh]{display:none}
  html[lang="en"] [data-en]{display:revert}
</style>
</head>
<body>

<div class="langbar">
  <button class="langbtn" id="langToggle" type="button" aria-label="切换语言 / Switch language">
    <span data-zh>English</span><span data-en>中文</span>
  </button>
</div>

<header class="wrap">
  <p class="eyebrow">Glim Focus</p>
  <h1><span data-zh>它写过的话</span><span data-en>The things it wrote down</span></h1>
  <p class="updated"><span data-zh>共 %d 句 · 每次专注结束后，它会从中写下一句</span><span data-en>%d lines in all · after each session it writes one of them</span></p>
  <p class="lede">
    <span data-zh>这不是数据摘要，是它注意到的事。有时候写的是你 ——「你起身时碰了一下杯子，我听见了。」；有时候写的是它自己 —— 窗外的鸟、楼下的扫地声、它睡着的那一小会儿。</span>
    <span data-en>Not a summary of numbers — something it noticed. Sometimes it writes about you. Sometimes about itself: the bird outside, a broom downstairs, the moment it fell asleep.</span>
  </p>
  <p class="lede">
    <span data-zh>下面是它的全部句子。同一个情境不会连着重复同一句，所以你不会连续两天读到同一行。</span>
    <span data-en>These are all of them. It never repeats the same line twice in a row, so you won't read the same sentence two days running.</span>
  </p>
</header>

<main class="wrap">
%s
  <a class="back" href="/">&larr; <span data-zh>回首页</span><span data-en>Back to home</span></a>
</main>

<footer>
  <div class="wrap">
    <span data-zh>© 2026 Glim Focus · 每一句都出自 app 内的文案池，本页由脚本生成</span>
    <span data-en>© 2026 Glim Focus · Every line comes from the app's own copy pools; this page is generated by script</span>
  </div>
</footer>

<script>
(function () {
  var KEY = 'glim-lang';
  var stored = null;
  try { stored = localStorage.getItem(KEY); } catch (e) {}
  var initial = stored || ((navigator.language || 'zh').toLowerCase().indexOf('zh') === 0 ? 'zh-CN' : 'en');
  document.documentElement.lang = initial;
  try { localStorage.setItem(KEY, initial); } catch (e) {}
  document.getElementById('langToggle').addEventListener('click', function () {
    document.documentElement.lang = document.documentElement.lang === 'en' ? 'zh-CN' : 'en';
    try { localStorage.setItem(KEY, document.documentElement.lang); } catch (e) {}
  });
})();
</script>
</body>
</html>
"""

if __name__ == "__main__":
    main()
