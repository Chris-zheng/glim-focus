# -*- coding: utf-8 -*-
"""给模拟器的 glim.db 播种一份"用了两个月的账号"，供商店截图使用。

不改 app 代码：截图用的假数据不该有机会混进发布包。

**每条 INSERT 都写死列名**，不要图省事写 `INSERT INTO t VALUES (?,...)`。
2026-11-08 这个脚本就是这么坏掉的：v8→v9 迁移给 `cat_diary` 加了 `note` 列，
位置参数当场对不上（"table cat_diary has 6 columns but 5 values were supplied"），
而它只在出商店截图那天才会跑一次，坏了几个月也没人知道。
写上列名，以后加列它照样跑，新列取默认值。
"""
import sqlite3, sys, time, random, datetime

db, lang = sys.argv[1], sys.argv[2]
random.seed(20260908)

now = int(time.time() * 1000)
DAY = 86_400_000
today = datetime.date.today()

INTENTS = ["deep_work", "study", "reading", "coding", "creative", "meditation"]
WEIGHTS = [34, 22, 18, 14, 8, 4]

con = sqlite3.connect(db)
cur = con.cursor()
for t in ("focus_sessions", "cat_diary", "cat_letter", "skin_ownership", "cat_profile"):
    cur.execute(f"DELETE FROM {t}")

# —— 会话：过去 56 天，近 12 天连续（streak=12）——
rows, total_completed_min, sid = [], 0, 0
for d in range(56, -1, -1):
    if d > 12 and random.random() < 0.35:
        continue                      # 早期有断档，热力图才有呼吸
    n = 1 if d > 12 else random.choice([1, 2, 2, 3])
    for k in range(n):
        sid += 1
        hour = random.choice([7, 9, 10, 14, 15, 16, 20, 21, 22])
        planned = random.choice([25, 25, 25, 45, 60]) * 60
        done = random.random() < 0.86
        actual = planned if done else int(planned * random.uniform(0.35, 0.8))
        start_date = today - datetime.timedelta(days=d)
        started = int(datetime.datetime.combine(
            start_date, datetime.time(hour, random.randint(0, 50))).timestamp() * 1000)
        ended = started + actual * 1000
        if ended > now:
            ended, started = now - 600_000, now - 600_000 - actual * 1000
        intent = random.choices(INTENTS, WEIGHTS)[0]
        if done:
            total_completed_min += actual // 60
        rows.append((f"s{sid}", started, ended, planned, actual, intent,
                     max(1, actual // 300), ended, 0, "completed" if done else "manual"))
cur.executemany(
    "INSERT INTO focus_sessions (id, startedAt, endedAt, plannedSeconds, actualSeconds,"
    " intentId, expEarned, updatedAt, tombstone, settleReason)"
    " VALUES (?,?,?,?,?,?,?,?,?,?)", rows)

# —— 猫：灵猫（≥600 完成分钟）——
cur.execute("INSERT INTO cat_profile (id, exp, formLevel, currentSkinId, name, namedAt,"
            " awakened, completedMinutes, lastIntentId, updatedAt, tombstone)"
            " VALUES (?,?,?,?,?,?,?,?,?,?,?)",
            ("default", total_completed_min * 3, 3, "maine_coon",
             "Pepper" if lang == "en" else "胡椒", now - 40 * DAY, 1,
             total_completed_min, "deep_work", now, 0))

# —— 皮肤：解锁 12 款，留 8 款锁着（图鉴要同时展示"已得"和"可追"）——
#
# 2026-12-22 从 7/12 改到 12/20：#115 把 T12 的六款意图成就皮肤补齐，
# 目录从 12 款变成 20 款（SkinCatalog 实测 20 条、isPro = true 为 0 条）。
# 原来的 7 款在 20 格的图鉴里只填三分之一，看着像个新账号，
# 而商店截图的标题是"二十款水彩皮肤"——图文对不上。
#
# 这 12 款是故意挑的，要让图鉴一眼讲出三件事：
#   · 时长线走完了（橘猫 3h / 美短 10h / 金吉拉 30h 全解锁）
#   · 习惯线在路上（咖啡大师、晨光、迷雾夜、节奏——深夜与清晨的猫都有）
#   · 意图线刚起步（学者/书虫/极客 已得，大师/缪斯/禅 还锁着，
#     正好对应描述里那句"想集齐就得真的去做那件事"）
# 传说与超传说(深海/闪电/时间守望者/天使/凤凰)一律留锁——它们是长期目标。
UNLOCKED = ["maine_coon", "orange", "american_shorthair", "chinchilla",
            "coffee_master", "focus_buddy", "rhythm", "misty_night", "morning_glory",
            "scholar", "bookish", "geek"]
for i, s in enumerate(UNLOCKED):
    cur.execute("INSERT INTO skin_ownership (skinId, unlockedAt, updatedAt, tombstone)"
                " VALUES (?,?,?,?)",
                (s, now - (44 - i * 3) * DAY, now, 0))

# —— 日记：直接用线上模板的真实产出，不另造文案 ——
DIARY = {
    "zh": ["午后你深度工作了 52 分钟，阳光正好落在我们中间。光慢慢挪走了。",
           "今天你在深夜编程，我陪你到二十三点一十分。",
           "清晨的阅读，我趴在旁边，看光慢慢亮起来。",
           "你起身时碰了一下杯子，我听见了。",
           "傍晚你回来坐了一会儿，学习到十九点四十分。"],
    "en": ["Afternoon deep work, 52 minutes long — the sun landed between us. The light drifted off.",
           "You worked deep into the night — I stayed till 11:10 PM.",
           "Morning reading: I lay beside you as the light came in.",
           "You knocked your cup when you stood up. I heard it.",
           "You came back in the evening and stayed with studying till 7:40 PM."],
}
for i, sen in enumerate(DIARY[lang]):
    d = today - datetime.timedelta(days=i)
    cur.execute("INSERT INTO cat_diary (id, date, sentence, sessionId, updatedAt)"
                " VALUES (?,?,?,?,?)",
                (d.isoformat(), d.isoformat(), sen, None, now - i * DAY))

LETTER = {
 "zh": "又到周日了。\n\n这周你来了 14 次。\n这周最久的一次专注，你坐了 60 分钟。我一直趴在旁边。\n昨天有只鸟停在窗外，我看了很久，它飞走了。\n\n你慢慢来。\n—— 胡椒",
 "en": "It's Sunday again.\n\nYou came by 14 times this week.\nYour longest session this week — 60 minutes. I stayed right beside you.\nA bird landed outside yesterday. I watched a long time. Then it left.\n\nTake your time.\n—— Pepper",
}
# 灯下信是**每周一封**。账号跨了 8 周，就该有 8 封 ——
# 原先只种一封，日记页顶上写的是"1 封信 / 1 letters"：既不像一个用了两个月的人，
# 也让"往期信件"那个折叠区在截图里完全看不见。
# （顺带躲开一个英文文案 bug：diary_book_subtitle 的 letters 没有做单复数，
#  真有 1 封的时候会写成 "1 letters"。那是文案的问题，不该靠假数据遮住，
#  这里只是把演示账号做对 —— bug 另说。）
WEEKS = 8
for w in range(WEEKS):
    ws = today - datetime.timedelta(days=today.weekday() + 7 * (w + 1))
    cur.execute("INSERT INTO cat_letter (id, weekStart, content, updatedAt)"
                " VALUES (?,?,?,?)",
                (ws.isoformat(), ws.isoformat(), LETTER[lang], now - w * 7 * DAY))

con.commit()
cur.execute("SELECT COUNT(*), SUM(actualSeconds)/3600 FROM focus_sessions")
n, hrs = cur.fetchone()
print(f"  会话 {n} 次 · 累计 {hrs} 小时 · 完成 {total_completed_min} 分钟 · "
      f"皮肤 {len(UNLOCKED)}/20 · 灯下信 {WEEKS} 封 · 语言 {lang}")
con.close()
