# Glim Focus · 文案扩充草案（日记 · 灯下信 · 问候）v1

> 起草：2026-09-07 · 状态：**已审校（2026-09-07），待定稿确认**
> 审校：2 处已订正（中断 #8、闲笔 #7）；3 处保留待你拍板；2 处实现问题需确认（机制分支、问候分档）
> 机制侧实现见 `fix/skin-unlock-gate` 分支（非草案所注 `413c3da`），本文定稿后填入该分支或 main。
> 每一条都请当作草稿看 —— 我写的是骨架和方向，语气的最后一公里你来收。

---

## 写之前：三条判据

这三条是我在读现有文案时反复用到的标准，先说清楚，改稿时好对齐。

**一、变化必须来自不同的内容，不是改写。**
「阳光正好落在我们中间」和「阳光落在我们之间」在用户眼里是同一句。
池子扩到 8 条却全是近义句，感受和 2 条一样。所以每条都得有一个**新的具体物件或动作**：
纸箱、水杯的水痕、窗外的鸟、暖气片、你放在桌角的耳机。

**二、长短要参差。**
现在每篇日记都是「一个句子、主谓宾、句号收尾」。
机制侧已经支持追加补句，所以主句池里请**故意混入几条很短的**——
「你来过。」「今天很短。」这种。短句是长度分布里最有效的那一档。

**三、猫不评价，只记录。**
「你今天很棒」是评价，「你把水杯放在左边，和上次一样」是记录。
记录比夸奖更像陪伴，也更不容易腻——夸奖第三次就假了，观察不会。
现有文案在这点上做得不错（「我一直趴在旁边」），保持住。

---

## 一、猫咪日记

### 1.1 时段主句（每档目标 8 条）

现有各 2 条，均保留在列表开头，新增的排在后面。

#### morning（5–11 点）

| # | 中文 | English |
|---|---|---|
| 1 | 今天你{时段}就开始了，我陪你到{结束时刻}。 | You started early today — I stayed until {endTime}. |
| 2 | 清晨的{意图}，我趴在旁边，看光慢慢亮起来。 | Morning {intent}: I lay beside you as the light came in. |
| 3 | 你今天来得比太阳还早。 | You got here before the sun did. |
| 4 | 早上你倒了杯水就坐下了，那杯水后来凉了。 | You poured a glass of water and sat down. It went cold. |
| 5 | 窗户开着，早上的风有点凉，你没关。 | The window was open. The morning air was cool. You left it. |
| 6 | 你{意图}的时候打了两个哈欠，我也想睡。 | You yawned twice while doing {intent}. It made me sleepy too. |
| 7 | 今天开始得很轻。 | Today started quietly. |
| 8 | 楼下有人在扫地，你好像没听见。 | Someone was sweeping downstairs. You didn't seem to notice. |

#### afternoon（12–16 点）

| # | 中文 | English |
|---|---|---|
| 1 | 午后你{意图}了{时长}，阳光正好落在我们中间。 | Afternoon {intent}, {duration} long — the sun landed between us. |
| 2 | 你{意图}的时候，窗外有风，我听着。 | While you did {intent}, the wind passed the window. I listened. |
| 3 | 下午的光挪得很慢，挪到你手边的时候你还在。 | The afternoon light moved slowly. It reached your hand and you were still there. |
| 4 | 你{意图}了{时长}。中间我睡着了一次。 | {duration} of {intent}. I fell asleep once in the middle. |
| 5 | 今天下午很热，你把袖子卷起来了。 | It was warm this afternoon. You rolled up your sleeves. |
| 6 | 你坐的位置有点晒，你没挪。 | Your spot was in the sun. You didn't move. |
| 7 | 下午过得很快。 | The afternoon went fast. |
| 8 | 你翻东西的声音，一下一下的。 | The sound of you turning pages, one after another. |

#### evening（17–20 点）

| # | 中文 | English |
|---|---|---|
| 1 | 傍晚你回来坐了一会儿，{意图}到{结束时刻}。 | You came back in the evening and stayed with {intent} till {endTime}. |
| 2 | 天色暗下来的时候，你还在。 | When the sky darkened, you were still here. |
| 3 | 你回来的时候带着外面的味道。 | You came back smelling like outside. |
| 4 | 灯是你进门以后才开的，开得有点晚。 | You turned the light on after you sat down. A little late. |
| 5 | 傍晚你{意图}了{时长}，没开音乐。 | {duration} of {intent} this evening. No music. |
| 6 | 今天的傍晚很长。 | The evening was long today. |
| 7 | 外面有人在喊孩子回家吃饭。 | Someone outside was calling a kid home for dinner. |
| 8 | 你坐下之前站了一会儿，我不知道你在想什么。 | You stood a moment before sitting down. I don't know what you were thinking. |

#### night（21–4 点）

| # | 中文 | English |
|---|---|---|
| 1 | 今天你在深夜{意图}，我陪你到{结束时刻}。 | You worked deep into the night — I stayed till {endTime}. |
| 2 | 深夜很安静，只有你的呼吸和我的。 | The night was still. Just your breathing, and mine. |
| 3 | 这么晚了。我没催你。 | It's late. I didn't say anything. |
| 4 | 你{意图}到{结束时刻}。楼里只剩你这一盏灯。 | {intent} until {endTime}. Yours was the last light in the building. |
| 5 | 夜里你揉了三次眼睛。 | You rubbed your eyes three times tonight. |
| 6 | 深夜的{意图}，{时长}。我一直没睡。 | {duration} of {intent}, late at night. I stayed awake. |
| 7 | 很晚了，风停了。 | Late. The wind had stopped. |
| 8 | 你今天没有开大灯。 | You didn't turn on the overhead light tonight. |

### 1.2 补句（coda，每档目标 6 条）

**这是新机制。** 35% 概率追加在主句后面，作用是让长度参差。
补句不承载信息，只补一个观察——所以**不能有槽位**，也不能和主句抢焦点。

| 时段 | 中文（6 条） | English |
|---|---|---|
| morning | 我打了个哈欠。／杯子还在原来的位置。／窗台上有一小块光。／我没动。／外面开始有人声了。／你的手机扣着放。 | I yawned. / The cup hadn't moved. / A patch of light on the sill. / I stayed put. / Voices started outside. / Your phone lay face down. |
| afternoon | 光慢慢挪走了。／我翻了个身。／有只虫子撞了两次窗。／风把纸吹起来一角。／我一直听着。／你没喝水。 | The light drifted off. / I rolled over. / A bug hit the window twice. / The wind lifted a corner of the paper. / I kept listening. / You didn't drink your water. |
| evening | 灯亮着。／我蹲在你影子里。／外面的天全黑了。／我没看别处。／楼下有车经过。／你的椅子响了一声。 | The lamp stayed on. / I sat in your shadow. / It went fully dark outside. / I didn't look away. / A car passed below. / Your chair creaked once. |
| night | 我在你脚边。／窗外没有声音了。／灯很暗。／我眯着眼。／你打了个哈欠。／很安静。 | I was by your feet. / No more sound outside. / The lamp was dim. / I kept my eyes half closed. / You yawned. / It was quiet. |

### 1.3 中断（目标 8 条，现有 4 条保留）

| # | 中文 | English |
|---|---|---|
| 1–4 | *（现有四条保留）* | |
| 5 | 你起来倒了水，回来的时候位置还热着。 | You got up for water. Your spot was still warm when you came back. |
| 6 | 有人敲门，你去了一趟。我在原地。 | Someone knocked. You went. I stayed. |
| 7 | 你走开的时候忘了合上东西，我看了两眼。 | You left it open when you stepped away. I had a look. |
| 8 | 你起身时碰了一下杯子，我听见了。 | You knocked your cup when you stood up. I heard it. |

> 订正（2026-09-07）：原第 8 条「中间断了一次。没关系，接着来就好。」含劝勉（"接着来就好"把陪伴变成考核，违反判据三）。
> 改为纯观察——碰杯是新的物件动作，与第 1/3/5 条不撞。

### 1.4 未完成（目标 8 条，现有 4 条保留）

> 这一档最敏感。**不要出现任何暗示遗憾或劝勉的句子**——
> 「下次一定要坚持」「差一点就完成了」这类会把陪伴变成考核。
> 猫的立场是：你来了就够了。

| # | 中文 | English |
|---|---|---|
| 1–4 | *（现有四条保留）* | |
| 5 | 你来过。 | You came by. |
| 6 | 今天只坐了一小会儿。窗台没变。 | Just a little while today. The sill hasn't changed. |
| 7 | 你走的时候把椅子推回去了。 | You pushed the chair back in when you left. |
| 8 | 短短的一次。我记着了。 | A short one. I've noted it down. |

### 1.5 破纪录（目标 6 条，现有 **1** 条）

> 现有只有 1 条 —— 破纪录是情绪最高的时刻，却是全 app 变化最少的文案，
> 每次刷新纪录都收到一模一样的话。这一档优先级最高。

| # | 中文 | English |
|---|---|---|
| 1 | 你{意图}了{时长}，是这个月最久的一次。我一直趴在旁边。 | *（现有）* |
| 2 | {时长}。这是我陪你坐过最久的一次。 | {duration}. The longest I've sat with you. |
| 3 | 今天你没停。{时长}，我数着的。 | You didn't stop today. {duration} — I was counting. |
| 4 | {时长}，比以前都久。我腿都麻了。 | {duration}, longer than ever. My legs went numb. |
| 5 | 你{意图}了{时长}。中间我走了一圈又回来，你还在。 | {duration} of {intent}. I walked a lap and came back. You were still there. |
| 6 | 这次很久。久到光都换了个方向。 | This one was long. Long enough for the light to change direction. |

### 1.6 首次某意图（保持每类 1 条）

一生只出现一次，不需要池子。现有 6 条保留不动。

---

## 二、灯下信

### 2.1 招呼（目标 8 条，现有 3 条保留）

| # | 中文 | English |
|---|---|---|
| 1–3 | 你好呀，／最近好吗？／嗨， | Hello, / How have you been? / Hi, |
| 4 | 又到周日了。 | It's Sunday again. |
| 5 | 写点什么给你。 | Writing you a little something. |
| 6 | 这周过得怎么样？ | How was your week? |
| 7 | 我在窗台上，天还没黑。 | I'm on the sill. It's not dark yet. |
| 8 | 好久没写了。 | It's been a while since I wrote. |

### 2.2 收束（目标 8 条，现有 3 条保留）

| # | 中文 | English |
|---|---|---|
| 1–3 | 下周见。／照顾好自己。／我在这儿。 | See you next week. / Take care of yourself. / I'll be here. |
| 4 | 不用回信。 | No need to write back. |
| 5 | 天要黑了，就写到这。 | It's getting dark. I'll stop here. |
| 6 | 你慢慢来。 | Take your time. |
| 7 | 记得吃饭。 | Remember to eat. |
| 8 | 我先去睡了。 | I'm going to sleep now. |

### 2.3 闲笔（**新增机制**，目标 12 条）

> 这是整份草案里我最想让你留意的一档。
>
> 现在的信通篇是「你来了 N 次、最久 M 分钟、缺席 K 天」——是周报，不是信。
> 真实的信里一定有**与收信人无关的废话**：写信的人自己那点事。
> 这一句的作用不是提供信息，是把「统计汇报」变回「猫在跟你说话」。
>
> 判断标准很简单：**这句话删掉，信里的信息量一点不少。**
> 如果一条闲笔能被概括成数据，那它就还不是闲笔。

| # | 中文 | English |
|---|---|---|
| 1 | 纸箱我睡塌了一块，还挺舒服的。 | I flattened one side of the cardboard box. It's comfortable now. |
| 2 | 昨天有只鸟停在窗外，我看了很久，它飞走了。 | A bird landed outside yesterday. I watched a long time. Then it left. |
| 3 | 这周下过一场雨，声音很大。 | It rained once this week. Loud. |
| 4 | 你放在桌角那个东西，我碰掉过一次，又推回去了。 | That thing on the corner of your desk — I knocked it off once, then pushed it back. |
| 5 | 我最近喜欢趴在你椅子上，那里有味道。 | I've been lying on your chair lately. It smells like you. |
| 6 | 隔壁的猫又来了，我们隔着窗看了一会儿。 | The neighbor's cat came by again. We looked at each other through the glass. |
| 7 | 我把毛蹭到你衣服上了。 | I got fur on your clothes. |

> 订正（2026-09-07）：原第 7 条英文 "Sorry." 是人类化的道歉——猫不道歉，只记录；且英中同义直译。
> 删掉"抱歉"后是纯记录，更贴猫的基调。
| 8 | 阳光这周挪了位置，我也跟着挪了。 | The sun moved this week. I moved with it. |
| 9 | 有一天半夜我在屋里跑了几圈，你没醒。 | One night I ran laps around the room. You didn't wake up. |
| 10 | 你的水杯我闻过了，没什么味道。 | I sniffed your cup. It didn't smell like much. |
| 11 | 这周风大，窗户响了好几次。 | Windy week. The window rattled a few times. |
| 12 | 我数过窗台的格子，一共九块。 | I counted the tiles on the sill. Nine. |

---

## 三、每日问候（welcome_1..4）

现在每档只有 1 条，且按离开天数固定映射 —— 完全可预测。
建议每档扩到 5 条，仍按天数分档，档内随机。

> 分档的语义要守住：天数越多，语气越克制，**不能越委屈**。
> 「你终于回来了」这种会让偶尔用一次的人有负担，而那正是最需要留住的人。

| 档 | 触发 | 中文（每档 5 条，此处各列 3 条示例） |
|---|---|---|
| 1 | 1 天 | 你走后它睡了三觉。／窗台的位置它没让。／它刚醒，就听见你了。 |
| 2 | 2–5 天 | 窗台的太阳挪过好几次位置。／这几天它没怎么动地方。／它换过几次姿势，一直朝着门。 |
| 3 | 6–12 天 | 风把窗台吹了一遍又一遍，它还在等。／它数过几次日出了。／窗户开过又关上，它一直在。 |
| 4 | 13 天以上 | 它把你常坐的位置守着呢。／位置还在，一直都在。／它没走远。 |

> 订正（2026-09-07，对应审校第 7 条）：档位改为与 `HomeScreen` 现有判定一致
> （gap `1 / 2–5 / 6–12 / 13+`），按你给的默认方案 (a) —— 文案迁就实现，不动判定逻辑。
>
> 随之重写了档 2 的五条：原文案写死「挪了**两**次位置」「这**两**天」，
> 而档 2 实际覆盖 2–5 天，离开 5 天回来会读到一句明确说错的话。
> 计数一律改成模糊量词，这也是这一档唯一需要改的地方 ——
> 档 3、档 4 本来就没有硬编码天数。

英文同步各 5 条，此处略 —— 定稿后我一并补齐。

---

## 四、数量小结与优先级

| 面 | 现有 | 目标 | 新增（中） | 优先级 |
|---|---|---|---|---|
| 日记·破纪录 | 1 | 6 | +5 | **最高**（高光时刻零变化） |
| 日记·时段 ×4 | 各 2 | 各 8 | +24 | 高（每次专注都出现） |
| 日记·补句 ×4 | 0 | 各 6 | +24 | 高（长度参差靠它） |
| 灯下信·闲笔 | 0 | 12 | +12 | **最高**（去周报感的关键） |
| 日记·未完成 | 4 | 8 | +4 | 中 |
| 日记·中断 | 4 | 8 | +4 | 中 |
| 灯下信·招呼／收束 | 各 3 | 各 8 | +10 | 中 |
| 问候 ×4 | 各 1 | 各 5 | +16 | 低（触发频率低） |

中文合计新增约 **99 条**，英文同量。

---

## 五、订正说明

改稿时直接在本文表格里改就行。我需要的最终产物就是这些表格 ——
定稿后由我填进 `DiaryTemplates.kt` / `LetterGenerator.kt` / `strings.xml`，
并补一条测试确认每个池子达到了目标条数（防止以后有人删句子删回去）。

### 审校记录（2026-09-07 复核，逐条对照三条判据 + 现有实现）

**已订正：**

1. **中断 #8**「中间断了一次。没关系，接着来就好。」→ 改为「你起身时碰了一下杯子，我听见了。」
   ——"接着来就好"是劝勉（判据三：猫不评价；"没关系"也在安抚），且与补句的宽容设定重复。
   改句是纯观察 + 新物件动作（杯子），不撞 1/3/5 条。
2. **灯下信闲笔 #7**「我把毛蹭到你衣服上了，抱歉。」→ 删"抱歉"。
   ——猫不道歉；人类化道歉同时弱化"只记录"基调，英文 Sorry 是同义直译，删后两版都更干净。

**审校通过但请你留意（未改，等你拍板）：**

3. **深夜档 #3**「这么晚了。我没催你。」—— 我判断这句**在线内**：
   它在记录猫自己"没做什么"（=没催），不是评价用户；且它正是产品"不催促"哲学的第一人称化，
   是全池里最贴《沉浸感》立意的一句。若你想更保守，可改为「灯还亮着。我没出声。」—— 由你定。
4. **灯下信收束 #7**「记得吃饭。」—— 偏"叮嘱"，比现有"照顾好自己"更具体、更接近唠叨。
   我倾向保留（收束档允许一点温度），但它与判据三的边界比闲笔更近，标出供你判断。
5. **午间 #4 / 破纪录 #4** 的猫自我暴露（"我睡着了一次""我腿都麻了"）—— 与"偏静的猫"基调略冲突，
   但自我暴露是"活物感"的来源，我认为是资产不是瑕疵，保留。
5b. **猫的性格基调（原第 1 问）**：整体**偏静**，但允许零星顽皮 ——
   闲笔 #9「半夜跑了几圈，你没醒」**保留**：它发生在"你没醒"的独处时刻，
   是猫自己那点事（正是闲笔该有的内容），不是对用户的调皮，不破坏陪伴感。
   「我数过窗台的格子，一共九块」（#12）也是同类的静式顽皮，保留。
   「抱歉」那条已删（见第 2 条）。判定：**静为骨、偶尔活一下，且只发生在猫独处时**。

**机制与实现核对（重要）：**

6. 草案开头写的"机制侧已完成（`413c3da`）"—— 该提交号在本仓库**不存在**。
   实际的机制 + 文案实现位于 **`fix/skin-unlock-gate` 分支**：
   `d414b44`（防重复机制重做）、`edd26cc`（英文槽位修复）、`d378189`（已按本草案填入第一版，51 条测试过）。
   若你在 main 上找不到这些改动，是因为该分支尚未合入 —— 请确认是否要把 fix 分支合入 main，草案才真正"落地"。
7. **问候分档与实现不一致**：草案第三部分写「1 天 / 2–3 天 / 4–7 天 / 8 天以上」，
   但 HomeScreen 现在的档位是 gap `1 / 2–5 / 6–12 / 13+`（`gap>=13→4档`）。二选一：
   (a) 文案按现有档位重分（推荐，避免动判定逻辑）；(b) 改判定逻辑与草案对齐 —— 你定，默认走 (a)。

**英文口径确认：** 同意草案做法——英文不是逐字直译而是按同义重写（更地道的母语句）。
上面两处订正已同步应用两版；后续条目都按此口径。

---

> 若确认以上，把本文档状态改为**定稿**；我再把定稿文案同步进 `fix/skin-unlock-gate` 分支的 d378189 之上（覆盖第一版），或等你先把该分支合入 main。
