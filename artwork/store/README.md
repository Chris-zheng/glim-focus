# 商店截图生成

两个脚本，可重复产出 App Store 素材。图片本身**不进 git**
（单次约 90MB，且每次发版都会重拍），只保留生成方式。

## 1. 播种演示数据

```bash
python3 seed_demo_data.py <模拟器里的 glim.db 路径> <zh|en>
```

全新安装是一只 0 分钟的幼猫，截图会很空。这个脚本直接写模拟器的
SQLite，造出一份"用了两个月的账号"：53 次会话、连续 15 天、
灵猫形态、7/12 皮肤已解锁、5 条日记 + 1 封灯下信。

**不在 app 里加播种代码**：截图用的假数据不该有机会混进发布包。

找库路径：
```bash
xcrun simctl get_app_container <UDID> com.chaozheng.glim data
# 库在 .../Documents/glim.db
```

注意两个坑：
- `cat_profile` 的主键是 `'default'`，不是 `'cat'`
- 写库前必须 `simctl terminate`，否则 Room 的内存态会盖掉播种结果

## 2. 合成商店图

```bash
python3 compose_store_images.py <裸截图目录> <输出目录>
```

宣纸底 + 暖金标题 + 圆角设备卡片 + 投影。标题用 app 同款霞鹜文楷，
保证商店页和 app 内是同一副嗓子。文案表在脚本里的 `CAPTIONS`。

## 尺寸槽位

```bash
# 默认只出 6.9"
python3 compose_store_images.py raw composed

# 指定槽位，逗号分隔
python3 compose_store_images.py raw composed iPhone69,iPhone65
```

| 槽位标签 | 尺寸 | 对应 |
| :--- | :--- | :--- |
| `iPhone69` | 1320×2868 | App Store 6.9" |
| `iPhone65` | 1284×2778 | App Store 6.5" |
| `iPhone65alt` | 1242×2688 | 6.5" 的另一可选尺寸，后台两个都收 |

**合成图是按目标尺寸原生渲染的，不是把成品缩放**。6.9" 与 6.5" 的宽高比
差约 0.4%，缩放会轻微变形；换一块画布重排标题、把截图放进卡片才不会。

裸图没法这么办（它就是那张截图），所以走「按宽缩放 + 底部裁十几像素」：
1320→1284 裁 12px，1320→1242 裁 11px，落在 home 指示条一带，无内容损失。

## 拍摄环境

| | 机型 | 输出尺寸 |
| :--- | :--- | :--- |
| iPhone 6.9" | iPhone 17 Pro Max | 1320×2868 |
| iPad 13" | iPad Pro 13-inch (M5) | 2064×2752 |

两者都精确命中 App Store 要求，不需要缩放。

状态栏统一：
```bash
xcrun simctl status_bar <UDID> override --time "9:41" \
  --batteryState charged --batteryLevel 100 --cellularBars 4 --wifiBars 3
```

语言切换（界面语言走 app 域 AppleLanguages，`app_lang` 只管生成内容）：
```bash
xcrun simctl spawn <UDID> defaults write com.chaozheng.glim AppleLanguages -array "zh-Hans"
xcrun simctl spawn <UDID> defaults write com.chaozheng.glim app_lang -string "zh"
```
