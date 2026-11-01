import WidgetKit
import SwiftUI

// MARK: - Glim 桌面小组件与 StandBy 待机模式实现
// 支持 .systemSmall (正方形轻量陪伴) 与 .systemMedium (长条陪伴手账)
// 完全适配 iOS 17+ 纯黑 StandBy 待机红黑夜光模式与桌面自然微光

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
            catName: "小满",
            awakened: true,
            todaySentence: "今天专注得很好，小猫正靠在你手边打盹。",
            activeDays: 7,
            unlocked: true
        )
    }

    func getSnapshot(in context: Context, completion: @escaping (GlimWidgetEntry) -> Void) {
        completion(fetchCurrentEntry())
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
        let todaySentence = userDefaults.string(forKey: "todaySentence") ?? "安静写字，小猫在看。"
        let activeDays = userDefaults.integer(forKey: "activeDays")
        // 未解锁时共享容器里本来就没有真实数据（Kotlin 侧的 widgetSnapshotFor 会整个清空）
        let unlocked = userDefaults.bool(forKey: "unlocked")

        return GlimWidgetEntry(
            date: Date(),
            todayMinutes: todayMinutes,
            formLevel: formLevel,
            catName: catName.isEmpty ? "小猫" : catName,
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
    private var isChinese: Bool {
        (Locale.current.language.languageCode?.identifier ?? "en").hasPrefix("zh")
    }

    var body: some View {
        VStack(spacing: 8) {
            Text("🐾")
                .font(.system(size: 28))
                .opacity(0.5)
            Text("Glim+")
                .font(.system(size: 15, weight: .semibold, design: .serif))
                .foregroundColor(Color(red: 0.95, green: 0.70, blue: 0.48))
            Text(isChinese ? "解锁后，它会住进你的桌面" : "Unlock it, and it moves to your home screen")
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
                Text("\(entry.todayMinutes) min")
                    .font(.system(size: 20, weight: .semibold, design: .rounded))
                    .foregroundColor(Color(red: 0.95, green: 0.70, blue: 0.48))

                Text(entry.activeDays > 0 ? "相伴 \(entry.activeDays) 天" : "今日专注时光")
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
                    Text("· 形态 \(entry.formLevel)")
                        .font(.system(size: 11))
                        .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
                }

                Spacer()

                HStack(alignment: .bottom, spacing: 4) {
                    Text("\(entry.todayMinutes)")
                        .font(.system(size: 32, weight: .semibold, design: .rounded))
                        .foregroundColor(Color(red: 0.95, green: 0.70, blue: 0.48))
                    Text("分钟")
                        .font(.system(size: 12))
                        .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
                        .padding(.bottom, 6)
                }

                Text(entry.activeDays > 0 ? "已相伴 \(entry.activeDays) 天" : "温和专注，不疾不徐")
                    .font(.system(size: 11))
                    .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
            }

            Divider()
                .background(Color.white.opacity(0.1))

            // 右侧今日手账暖心语录
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Text("今日猫咪手账")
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

                Text("打开 Glim 继续相伴 ›")
                    .font(.system(size: 10, weight: .medium))
                    .foregroundColor(Color(red: 0.64, green: 0.59, blue: 0.55))
            }
        }
        .padding(14)
    }
}

// MARK: - Widget Definition

/// 小组件库里那一条的语言。
///
/// `LockedWidgetView.isChinese` 是 View 里的私有属性，Widget 定义处够不着，
/// 所以这里放一份同样逻辑的文件级副本 —— 改语言判断记得两处一起改。
private var galleryIsChinese: Bool {
    (Locale.current.language.languageCode?.identifier ?? "en").hasPrefix("zh")
}

@main
struct GlimWidget: Widget {
    let kind: String = "GlimWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: GlimTimelineProvider()) { entry in
            GlimWidgetEntryView(entry: entry)
        }
        .configurationDisplayName(galleryIsChinese ? "微光猫" : "Glim Focus")
        .description(galleryIsChinese
            ? "静静陪伴在你桌面的水彩小猫，记录每一步温柔时光。"
            : "A quiet cat on your home screen, keeping today's focus.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
