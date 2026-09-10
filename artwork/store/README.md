# 商店截图生成

三个脚本，可重复产出 App Store 与 Google Play 素材。图片本身**不进 git**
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
- iOS：`xcrun simctl get_app_container <UDID> com.chaozheng.glim data`（库在 `.../Documents/glim.db`）
- Android：`adb exec-out run-as com.chaozheng.glim cat databases/glim.db`（含 WAL 需三件套一起拉，见下）

注意两个坑：
- `cat_profile` 的主键是 `'default'`，不是 `'cat'`
- 写库前必须终止 app（iOS `simctl terminate` / Android `am force-stop`），否则 Room 的内存态会盖掉播种结果

Android 播种回写流程：
```bash
# 拉备份(主库+wal+shm 到同目录，sqlite 会自动合并 WAL)
adb exec-out run-as com.chaozheng.glim cat databases/glim.db  > backup.db
adb exec-out run-as com.chaozheng.glim cat databases/glim.db-wal > backup.db-wal
python3 seed_demo_data.py backup.db zh
# 回写并清 WAL，让 Room 冷启动读主库
adb push backup.db /data/local/tmp/seed.db
adb shell run-as com.chaozheng.glim sh -c 'cp /data/local/tmp/seed.db databases/glim.db && rm -f databases/glim.db-wal databases/glim.db-shm'
```
界面语言在 app 设置页切换（写 `app_lang` + 平台层），切换后 app 重启生效。

## 2. 合成商店图

App Store（iOS 裸截图）：
```bash
python3 compose_store_images.py <裸截图目录> <输出目录>
```

Google Play（Android 裸截图）：
```bash
python3 compose_play_images.py <裸截图目录> <输出目录>
```
输入命名 `android_{zh|en}_{key}.png`（key 与 CAPTIONS 对齐：1_home / 2_stats /
3_skins / 4_diary / 5_setup / 6_focus / 7_settle）；输出 `Play_{lang}_{key}.png`。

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
| Android | Pixel 10 Pro 模拟器 | 1280×2856（Play 接受，可上传时裁 1080×2400） |

iPhone/iPad 精确命中 App Store 要求，不需要缩放。

状态栏统一：
```bash
xcrun simctl status_bar <UDID> override --time "9:41" \
  --batteryState charged --batteryLevel 100 --cellularBars 4 --wifiBars 3
```

### 语言切换（这里有坑，2026-09-11 踩过）

界面语言走 app 域 `AppleLanguages`，`app_lang` 只管日记/灯下信这类生成内容。

```bash
xcrun simctl spawn <UDID> defaults write com.chaozheng.glim AppleLanguages -array "zh-Hans"
xcrun simctl spawn <UDID> defaults write com.chaozheng.glim app_lang -string "zh"
xcrun simctl shutdown <UDID> && xcrun simctl boot <UDID>   # ← 这一步不能省
```

**必须重启模拟器**，原因有两层：

1. `simctl spawn defaults write <bundleid>` 写的是模拟器**全局**偏好位置，
   而 app 读的是自己数据容器里的 `Library/Preferences/<bundleid>.plist`。
   容器还是空的时候（刚装完、没在 app 里改过语言）两者恰好一致，所以看着能用；
   一旦用户在设置页切过语言，app 自己写过容器 plist，simctl 那条命令就再也不生效。
2. 直接用 PlistBuddy 改容器 plist 也没用 —— cfprefsd 在内存里缓存着旧值，
   而且会把缓存写回去覆盖你的修改。

重启模拟器会清掉 cfprefsd 的缓存，这是唯一稳定的做法。
判断是否生效：`xcrun simctl spawn <UDID> defaults read com.chaozheng.glim AppleLanguages`
返回对了不代表 app 会读到，**以界面实际显示为准**。
