import SwiftUI
import WidgetKit
import Shared

@main
struct iOSApp: App {
    init() {
        KoinKt.doInitKoin()
        // Kotlin 侧每次写完共享容器都会回调这里。WidgetCenter 是 Swift-only
        // （WidgetKit 没有 ObjC 接口），Kotlin/Native 看不见它 —— 所以刷新这一步
        // 只能由应用这边接上。不接的话桌面要等最多 30 分钟才跟上。
        WidgetBridge.shared.reloadTimelines = {
            WidgetCenter.shared.reloadAllTimelines()
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
