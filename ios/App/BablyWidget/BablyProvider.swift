import WidgetKit

struct BablyEntry: TimelineEntry {
    let date: Date
    let content: WidgetContent
}

struct BablyProvider: TimelineProvider {
    private static let refreshInterval: TimeInterval = 15 * 60

    func placeholder(in context: Context) -> BablyEntry {
        BablyEntry(date: Date(), content: .loaded(.sample))
    }

    func getSnapshot(in context: Context, completion: @escaping (BablyEntry) -> Void) {
        if context.isPreview {
            completion(placeholder(in: context))
            return
        }

        Task {
            completion(BablyEntry(date: Date(), content: await WidgetLoader.load()))
        }
    }

    // iOS decides how often it really comes back; this only says when it may.
    func getTimeline(in context: Context, completion: @escaping (Timeline<BablyEntry>) -> Void) {
        Task {
            let entry = BablyEntry(date: Date(), content: await WidgetLoader.load())

            completion(Timeline(entries: [entry], policy: .after(Date().addingTimeInterval(Self.refreshInterval))))
        }
    }
}
