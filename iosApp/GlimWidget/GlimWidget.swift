import WidgetKit
import SwiftUI
import ImageIO
import UniformTypeIdentifiers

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
    @Environment(\.widgetRenderingMode) var renderingMode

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
            // 全彩（桌面、StandBy 日间）铺纸；StandBy 夜间与锁屏走 .vibrant，
            // 系统会把内容转成去饱和单色并自行处理背景，这时给纸色会被当成
            // 一整块高亮 —— 夜里盯着一张发白的卡片不是「微光」。
            renderingMode == .fullColor ? Paper.bg : Color.black
        }
    }
}

// MARK: - 纸
//
// 这张卡原先是深灰底 + 一个 🐾 emoji —— 小组件库里写着「静静陪伴在你桌面的
// 水彩小猫」，点进去没有猫。现在画真的进来了，而它们全是画在纸上的。
//
// 底色是从 12 张展示图四角采样得来的 #FAFAFA（中性近白，不偏暖）。一分不差地
// 用这个值，是因为差一点点就会在图的边界上留一条可见的矩形缝；一样，画里的纸
// 和卡片的纸就是同一张纸，猫看起来是落在上面的，不是贴上去的。
enum Paper {
    static let bg = Color(red: 0.980, green: 0.980, blue: 0.980)       // 采样值 #FAFAFA
    static let ink = Color(red: 0.169, green: 0.153, blue: 0.141)      // 猫名等主文字
    static let inkSoft = Color(red: 0.227, green: 0.204, blue: 0.180)  // 日记正文
    static let muted = Color(red: 0.431, green: 0.396, blue: 0.361)    // 单位、天数
    static let accent = Color(red: 0.725, green: 0.408, blue: 0.173)   // 数字与 Glim+

    /// 纸色渐变。因为它和画里的纸是同一个值，看起来不像蒙了一层，
    /// 而像那块纸本来就空着 —— 字正好站在空处。
    static func fade(from: UnitPoint, to: UnitPoint, clearAt: Double, solidAt: Double) -> LinearGradient {
        LinearGradient(
            stops: [
                .init(color: bg.opacity(0), location: clearAt),
                .init(color: bg.opacity(0.88), location: (clearAt + solidAt) / 2),
                .init(color: bg, location: solidAt),
            ],
            startPoint: from,
            endPoint: to
        )
    }
}

// MARK: - 猫
//
// 图不打进扩展，由应用写进 App Group（见 shared 的 WidgetSnapshot.ios.kt）。
// 这样选的理由是皮肤目录会长：14 款皮肤 × 形态 × 睁眼与否的映射表只该有一份，
// 在 Kotlin 那边（SkinArt.kt），扩展只负责把文件画出来。打进扩展的话每加一款
// 皮肤就要改两处、导一次图，漏一处就是用户换了装而桌面上还是旧猫。
enum WidgetCat {
    private static let suiteName = "group.com.chaozheng.glim"
    private static let fileName = "widget-cat.jpg"

    /// 共享容器里的当前这只猫。
    ///
    /// **不要**换成 `UIImage(contentsOfFile:)`：原图 1143×2048，解出来约 9MB，
    /// 而小组件扩展的内存上限在 30MB 上下，两个尺寸一起渲染会被系统直接打死。
    /// 走 CGImageSource 的缩略图接口，在解码时就按目标尺寸降采样。
    private static func current(maxPixel: CGFloat) -> Image? {
        guard
            let dir = FileManager.default
                .containerURL(forSecurityApplicationGroupIdentifier: suiteName),
            let src = CGImageSourceCreateWithURL(
                dir.appendingPathComponent(fileName) as CFURL, nil),
            let cg = CGImageSourceCreateThumbnailAtIndex(src, 0, [
                kCGImageSourceCreateThumbnailFromImageAlways: true,
                kCGImageSourceCreateThumbnailWithTransform: true,
                kCGImageSourceThumbnailMaxPixelSize: maxPixel,
            ] as CFDictionary)
        else { return nil }
        return Image(decorative: cg, scale: 1)
    }

    /// 容器里没有图时的那一张（幼猫，随扩展一起打包，106KB）。
    /// 小组件库的预览就落在这里：一个从没打开过 app 的人容器里什么都没有，
    /// 而那恰恰是他唯一一次、也是在决定装不装的那一刻看见这只猫的机会。
    static func image(maxPixel: CGFloat) -> Image {
        current(maxPixel: maxPixel) ?? Image("WidgetCatSample")
    }
}

// MARK: - Locked (未解锁 Glim+)
struct LockedWidgetView: View {
    var body: some View {
        VStack(spacing: 8) {
            Text("🐾")
                .font(.system(size: 28))
                .opacity(0.45)
            Text("Glim+")
                .font(.system(size: 15, weight: .semibold, design: .serif))
                .foregroundColor(Paper.accent)
            Text(WidgetCopy.text("widget.locked.hint"))
                .font(.system(size: 10))
                .multilineTextAlignment(.center)
                .foregroundColor(Paper.muted)
        }
        .padding(16)
    }
}

// MARK: - Small Widget（整张卡是猫，底部纸上写今天）
struct SmallWidgetView: View {
    let entry: GlimWidgetEntry

    var body: some View {
        Color.clear
            // Color.clear 定住可用区域，猫在 overlay 里铺满再裁 ——
            // 直接把 scaledToFill 的图放进 ZStack 会让容器被撑成图的尺寸。
            .overlay { WidgetCat.image(maxPixel: 480).resizable().scaledToFill() }
            .clipped()
            .overlay { Paper.fade(from: .top, to: .bottom, clearAt: 0.42, solidAt: 0.74) }
            .overlay(alignment: .bottomLeading) {
                VStack(alignment: .leading, spacing: 1) {
                    HStack(alignment: .bottom, spacing: 3) {
                        Text("\(entry.todayMinutes)")
                            .font(.system(size: 22, weight: .semibold, design: .rounded))
                            .foregroundColor(Paper.accent)
                        Text(WidgetCopy.text("widget.unit.minutes"))
                            .font(.system(size: 11))
                            .foregroundColor(Paper.muted)
                            .padding(.bottom, 3)
                    }
                    .lineLimit(1)

                    Text(entry.activeDays > 0
                        ? WidgetCopy.count("widget.small.daysTogether", entry.activeDays)
                        : WidgetCopy.text("widget.small.today"))
                        .font(.system(size: 10))
                        .foregroundColor(Paper.muted)
                        .lineLimit(1)
                }
                .padding(14)
            }
    }
}

// MARK: - Medium Widget（左边是猫，右边是今天这页手账）
struct MediumWidgetView: View {
    let entry: GlimWidgetEntry

    var body: some View {
        HStack(spacing: 0) {
            Color.clear
                .frame(width: 112)
                .overlay { WidgetCat.image(maxPixel: 420).resizable().scaledToFill() }
                .clipped()
                // 右缘淡出，把猫交给文字那一侧，不留一条硬边
                .overlay { Paper.fade(from: .leading, to: .trailing, clearAt: 0.72, solidAt: 1.0) }

            VStack(alignment: .leading, spacing: 5) {
                HStack(spacing: 4) {
                    Text(entry.catName)
                        .font(.system(size: 14, weight: .medium, design: .serif))
                        .foregroundColor(Paper.ink)
                    Text(WidgetCopy.count("widget.medium.form", entry.formLevel))
                        .font(.system(size: 11))
                        .foregroundColor(Paper.muted)
                }
                .lineLimit(1)

                HStack(alignment: .bottom, spacing: 4) {
                    Text("\(entry.todayMinutes)")
                        .font(.system(size: 32, weight: .semibold, design: .rounded))
                        .foregroundColor(Paper.accent)
                    Text(WidgetCopy.text("widget.unit.minutes"))
                        .font(.system(size: 12))
                        .foregroundColor(Paper.muted)
                        .padding(.bottom, 6)
                }
                .lineLimit(1)

                Text(entry.activeDays > 0
                    ? WidgetCopy.count("widget.medium.daysTogether", entry.activeDays)
                    : WidgetCopy.text("widget.medium.unhurried"))
                    .font(.system(size: 11))
                    .foregroundColor(Paper.muted)

                Spacer(minLength: 4)

                // 原先这半边还有「今日猫咪手账」标题、一枚 sparkles 和
                // 「打开 Glim 继续相伴 ›」。都去掉了：标题在只剩一句话时是重复，
                // 那行提示是伪按钮（整张卡本来就可点），而它们占掉的正是猫的位置。
                Text(entry.todaySentence)
                    .font(.system(size: 11.5, design: .serif))
                    .foregroundColor(Paper.inkSoft)
                    .lineSpacing(3)
                    // 3 行，不是 2 行。同一句话英文比中文长约六成：中文两行塞得下，
                    // 英文就被截成「…The light drift…」。而这张卡的日记上方本来就空着
                    // 一块（Spacer 把它全吃了），够放第三行，不必动任何尺寸。
                    .lineLimit(3)
                    // 不加这句的话，上面的 Spacer 会把高度全抢走，两行的句子被压成
                    // 一行加省略号 —— 日记只剩半句，而那半句正是这张卡的内容。
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(.leading, 12)
            .padding(.trailing, 16)
            .padding(.vertical, 16)
            // 不撑满的话整个 HStack 会按内容宽度居中，猫那一列就离开了卡的左边 ——
            // 它自己那张纸和卡片的纸之间于是露出一圈看得见的矩形缝。
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .leading)
        }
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
        // WidgetKit 默认给内容加约 16pt 边距。留着的话猫是"贴"在卡上的一小张图，
        // 四周露出一圈card 的纸 —— 两张纸白得不完全一样（画是 #F8F8F9~#FBFBFB，
        // 卡是 #FAFAFA），那一圈就成了一条看得见的矩形缝。关掉它，让画出血到卡边，
        // 边距改由各个尺寸自己给文字留。
        .contentMarginsDisabled()
    }
}
