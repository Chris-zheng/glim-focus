import WidgetKit
import SwiftUI

// MARK: - Glim 桌面小组件与 StandBy 待机模式实现
// 支持 .systemSmall (正方形轻量陪伴) 与 .systemMedium (长条陪伴手账)
// 完全适配 iOS 17+ 纯黑 StandBy 待机红黑夜光模式与桌面自然微光

// MARK: - 文案
//
// 小组件原先把中文直接写死在 View 里，英文用户桌面上看到的是中文。
//
// 旧的两处 `Locale.current` 判断（`LockedWidgetView.isChinese` 与文件级
// `galleryIsChinese`）其实一直没生效：扩展 bundle 里**没有任何 .lproj**，
// effective language 恒等于开发语言 en，于是两处判断永远为 false ——
// 中文用户反而看到的是英文那一支。现在文案移进 en.lproj / zh-Hans.lproj，
// 由 bundle 解析，两处判断一并删掉。

/// 小组件全部用户可见文案的唯一出口。
///
/// 语言来源有两级：
///   1. App Group 里的 `appLang` —— 应用内语言选择的结果，由 app 显式写入。
///      必须这样传：应用内覆盖是往 **app 自己**的 defaults 域写 AppleLanguages
///      （见 shared 的 AppLanguage.ios.kt），小组件是另一个 bundle、另一个域，
///      读不到。少了这一步，用户在设置里选了中文、系统是英文时，
///      app 是中文而桌面上的小组件是英文。
///   2. 没有（新装、还没同步过）→ 回落到 `Bundle.main`，跟随系统语言。
///      zh 落 zh-Hans，其余一律落 en。
enum WidgetCopy {
    private static let suiteName = "group.com.chaozheng.glim"
    private static let appLangKey = "appLang"

    /// 应用内选定的语言，归一为 .lproj 的目录名；没有记录（新装、还没同步过）时为 nil。
    ///
    /// 刻意每次重新解析，不缓存：扩展进程可能跨一次语言切换继续存活，
    /// `static let` 缓存下来就会留着上一种语言的文案。
    /// `Bundle(path:)` 本身由 Foundation 做了缓存，这里不构成开销。
    private static var chosen: String? {
        guard let lang = UserDefaults(suiteName: suiteName)?.string(forKey: appLangKey) else {
            return nil
        }
        return lang.hasPrefix("zh") ? "zh-Hans" : "en"
    }

    private static var bundle: Bundle {
        guard
            let code = chosen,
            let path = Bundle.main.path(forResource: code, ofType: "lproj"),
            let localized = Bundle(path: path)
        else { return .main }
        return localized
    }

    static func text(_ key: String) -> String {
        NSLocalizedString(key, bundle: bundle, comment: "")
    }

    /// 带数量的文案。复数形态交给 .stringsdict，所以必须走格式化这一步 ——
    /// `NSLocalizedString` 返回的是 `%#@days@` 这样的模板，不是成品。
    ///
    /// locale 必须显式传、且与上面取到的 bundle 是同一种语言：复数档位
    /// （one / other）是按 locale 的语言规则挑的，默认的 `Locale.current` 跟的是
    /// **系统**语言。两者不一致时会挑错档 —— 系统中文、应用内选英文、
    /// 刚好第 1 天，中文规则只有 other，取到的就是 "1 days together"。
    static func count(_ key: String, _ value: Int) -> String {
        String(format: NSLocalizedString(key, bundle: bundle, comment: ""),
               locale: chosen.map(Locale.init(identifier:)) ?? .current,
               value)
    }
}

struct GlimWidgetEntry: TimelineEntry {
    let date: Date
    let todayMinutes: Int
    let formLevel: Int
    let catName: String
    let awakened: Bool
    let todaySentence: String
    let activeDays: Int
    /// 是否已解锁 Glim+。小组件属于 Glim+ 内容，未解锁时不显示任何真实数据
    let unlocked: Bool
}

struct GlimTimelineProvider: TimelineProvider {
    private let suiteName = "group.com.chaozheng.glim"

    func placeholder(in context: Context) -> GlimWidgetEntry {
        GlimWidgetEntry(
            date: Date(),
            todayMinutes: 45,
            formLevel: 1,
            catName: WidgetCopy.text("widget.placeholder.catName"),
            awakened: true,
            todaySentence: WidgetCopy.text("widget.placeholder.sentence"),
            activeDays: 7,
            unlocked: true
        )
    }

    func getSnapshot(in context: Context, completion: @escaping (GlimWidgetEntry) -> Void) {
        // 小组件库的预览走的是这里，不是 placeholder(in:) —— 不看 isPreview 的话，
        // 上面那套样例数据永远用不上，库里显示的就是真实状态：对还没解锁的人
        // 来说那是一扇门，而这是他唯一一次看到这个小组件的地方。
        // 真放到桌面上仍然按真实状态渲染（门还在），只有库里的那张图是样例。
        completion(context.isPreview ? placeholder(in: context) : fetchCurrentEntry())
    }

    func getTimeline(in context: Context, completion: @escaping (Timeline<GlimWidgetEntry>) -> Void) {
        let entry = fetchCurrentEntry()
        // 桌面组件每 30 分钟刷新一次，专注结算时通过 reloadAllTimelines 即刻刷新
        let nextUpdate = Calendar.current.date(byAdding: .minute, value: 30, to: Date()) ?? Date().addingTimeInterval(1800)
        let timeline = Timeline(entries: [entry], policy: .after(nextUpdate))
        completion(timeline)
    }

    private func fetchCurrentEntry() -> GlimWidgetEntry {
        let userDefaults = UserDefaults(suiteName: suiteName) ?? UserDefaults.standard
        let snapshotEpochDay = userDefaults.integer(forKey: "snapshotEpochDay")
        let todayEpochDay = Int(Calendar.current.startOfDay(for: Date()).timeIntervalSince1970 / 86400)
        let isToday = snapshotEpochDay == todayEpochDay
        let todayMinutes = isToday ? userDefaults.integer(forKey: "todayMinutes") : 0
        let formLevel = max(1, userDefaults.integer(forKey: "formLevel"))
        let catName = userDefaults.string(forKey: "catName") ?? ""
        let awakened = userDefaults.bool(forKey: "awakened")
        let todaySentence = userDefaults.string(forKey: "todaySentence")
            ?? WidgetCopy.text("widget.fallback.sentence")
        let activeDays = userDefaults.integer(forKey: "activeDays")
        // 未解锁时共享容器里本来就没有真实数据（Kotlin 侧的 widgetSnapshotFor 会整个清空）
        let unlocked = userDefaults.bool(forKey: "unlocked")

        return GlimWidgetEntry(
            date: Date(),
            todayMinutes: todayMinutes,
            formLevel: formLevel,
            catName: catName.isEmpty ? WidgetCopy.text("widget.fallback.catName") : catName,
            awakened: awakened,
            todaySentence: todaySentence,
            activeDays: activeDays,
            unlocked: unlocked
        )
    }
}

// MARK: - Widget View
struct GlimWidgetEntryView: View {
    var entry: GlimTimelineProvider.Entry
    @Environment(\.widgetFamily) var family

    var body: some View {
        Group {
            if !entry.unlocked {
                // 小组件是 Glim+ 内容。这里画的是一扇说明清楚的门，
                // 不是一堆 0 ——「0 分钟」会被读成「今天没专注」，那是说谎。
                LockedWidgetView()
            } else {
                switch family {
                case .systemSmall:
                    SmallWidgetView(entry: entry)
                case .systemMedium:
                    MediumWidgetView(entry: entry)
                default:
                    SmallWidgetView(entry: entry)
                }
            }
        }
        .containerBackground(for: .widget) {
            // StandBy 模式自动配合系统纯黑背景，日间桌面采用温润深色与棉纸暖光
            Color(red: 0.11, green: 0.12, blue: 0.15)
        }
    }
}

// MARK: - Locked (未解锁 Glim+)
struct LockedWidgetView: View {
    var body: some View {
        VStack(spacing: 8) {
            Text("🐾")
                .font(.system(size: 28))
                .opacity(0.5)
            Text("Glim+")
                .font(.system(size: 15, weight: .semibold, design: .serif))
                .foregroundColor(Color(red: 0.95, green: 0.70, blue: 0.48))
            Text(WidgetCopy.text("widget.locked.hint"))
                .font(.system(size: 10))
                .multilineTextAlignment(.center)
                .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
        }
        .padding(12)
    }
}

// MARK: - Small Widget (微光月亮 + 陪伴小猫 + 今日专注时长)
struct SmallWidgetView: View {
    let entry: GlimWidgetEntry

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text(entry.catName)
                    .font(.system(size: 13, weight: .medium, design: .serif))
                    .foregroundColor(Color(red: 0.94, green: 0.91, blue: 0.86))
                Spacer()
                Image(systemName: "moon.stars.fill")
                    .font(.system(size: 11))
                    .foregroundColor(Color(red: 0.94, green: 0.70, blue: 0.48))
            }

            Spacer()

            // 陪伴猫咪图标与呼吸光
            HStack {
                Spacer()
                Text("🐾")
                    .font(.system(size: 32))
                    .shadow(color: Color(red: 0.79, green: 0.55, blue: 0.25).opacity(0.3), radius: 8, x: 0, y: 0)
                Spacer()
            }

            Spacer()

            VStack(alignment: .leading, spacing: 2) {
                // 单位和中尺寸共用一个键。排版也照中尺寸拆开写：整行 20 号
                // 顶着「分钟」在 155pt 宽的小卡里会挤，单位降到 11 号既留出余量，
                // 两个尺寸的口径也终于一致了。
                HStack(alignment: .bottom, spacing: 3) {
                    Text("\(entry.todayMinutes)")
                        .font(.system(size: 20, weight: .semibold, design: .rounded))
                        .foregroundColor(Color(red: 0.95, green: 0.70, blue: 0.48))
                    Text(WidgetCopy.text("widget.unit.minutes"))
                        .font(.system(size: 11))
                        .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
                        .padding(.bottom, 3)
                }
                .lineLimit(1)

                Text(entry.activeDays > 0
                    ? WidgetCopy.count("widget.small.daysTogether", entry.activeDays)
                    : WidgetCopy.text("widget.small.today"))
                    .font(.system(size: 10))
                    .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
            }
        }
        .padding(12)
    }
}

// MARK: - Medium Widget (长条手账便签风格)
struct MediumWidgetView: View {
    let entry: GlimWidgetEntry

    var body: some View {
        HStack(spacing: 16) {
            // 左侧小猫与时长
            VStack(alignment: .leading, spacing: 6) {
                HStack(spacing: 4) {
                    Text(entry.catName)
                        .font(.system(size: 14, weight: .medium, design: .serif))
                        .foregroundColor(Color(red: 0.94, green: 0.91, blue: 0.86))
                    Text(WidgetCopy.count("widget.medium.form", entry.formLevel))
                        .font(.system(size: 11))
                        .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
                }

                Spacer()

                HStack(alignment: .bottom, spacing: 4) {
                    Text("\(entry.todayMinutes)")
                        .font(.system(size: 32, weight: .semibold, design: .rounded))
                        .foregroundColor(Color(red: 0.95, green: 0.70, blue: 0.48))
                    Text(WidgetCopy.text("widget.unit.minutes"))
                        .font(.system(size: 12))
                        .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
                        .padding(.bottom, 6)
                }

                Text(entry.activeDays > 0
                    ? WidgetCopy.count("widget.medium.daysTogether", entry.activeDays)
                    : WidgetCopy.text("widget.medium.unhurried"))
                    .font(.system(size: 11))
                    .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
            }

            Divider()
                .background(Color.white.opacity(0.1))

            // 右侧今日手账暖心语录
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Text(WidgetCopy.text("widget.medium.journalTitle"))
                        .font(.system(size: 11, weight: .medium))
                        .foregroundColor(Color(red: 0.94, green: 0.70, blue: 0.48))
                    Spacer()
                    Image(systemName: "sparkles")
                        .font(.system(size: 10))
                        .foregroundColor(Color(red: 0.94, green: 0.70, blue: 0.48).opacity(0.8))
                }

                Text(entry.todaySentence)
                    .font(.system(size: 12, design: .serif))
                    .foregroundColor(Color(red: 0.88, green: 0.85, blue: 0.80))
                    .lineSpacing(4)
                    .lineLimit(3)

                Spacer()

                Text(WidgetCopy.text("widget.medium.open"))
                    .font(.system(size: 10, weight: .medium))
                    .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
            }
        }
        .padding(14)
    }
}

// MARK: - Widget Definition

@main
struct GlimWidget: Widget {
    let kind: String = "GlimWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: GlimTimelineProvider()) { entry in
            GlimWidgetEntryView(entry: entry)
        }
        // 传 String（不是字面量）走的是 StringProtocol 那个重载，照原样显示，
        // 不会被再本地化一次 —— WidgetCopy 已经取好了。
        .configurationDisplayName(WidgetCopy.text("widget.gallery.name"))
        .description(WidgetCopy.text("widget.gallery.description"))
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
