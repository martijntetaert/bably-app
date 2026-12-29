import SwiftUI
import WidgetKit

struct WidgetLine: Hashable {
    let text: String
    var detail: String?
    var isOverdue = false
}

/// The colours of the app itself, in both themes.
private enum Palette {
    static let card = dynamic(light: 0xFFFFFF, dark: 0x262730)
    static let foreground = dynamic(light: 0x333448, dark: 0xEFEFF8)
    static let muted = dynamic(light: 0x6D6D7D, dark: 0xA3A3B1)
    static let accent = dynamic(light: 0x6062AA, dark: 0x9EA2E7)
    static let overdue = dynamic(light: 0xC92E3B, dark: 0xEA6A64)

    private static func dynamic(light: UInt32, dark: UInt32) -> Color {
        Color(UIColor { traits in
            let hex = traits.userInterfaceStyle == .dark ? dark : light

            return UIColor(
                red: CGFloat((hex >> 16) & 0xFF) / 255,
                green: CGFloat((hex >> 8) & 0xFF) / 255,
                blue: CGFloat(hex & 0xFF) / 255,
                alpha: 1
            )
        })
    }
}

struct ListWidgetView: View {
    @Environment(\.widgetFamily) private var family

    let title: String
    let emptyText: String
    let link: String
    let content: WidgetContent
    let count: (WidgetAnswer) -> Int
    let lines: (WidgetAnswer) -> [WidgetLine]

    private static let linesPerColumn = 4

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            header
            listing
            Spacer(minLength: 0)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
        .widgetURL(URL(string: link))
        .bablyBackground(Palette.card)
    }

    private var header: some View {
        HStack(alignment: .firstTextBaseline) {
            Text(title.uppercased())
                .font(.system(size: 11, weight: .bold))
                .kerning(0.6)
                .foregroundColor(Palette.muted)
                .lineLimit(1)
            Spacer(minLength: 4)

            if case let .loaded(answer) = content {
                Text("\(count(answer))")
                    .font(.system(size: 20, weight: .bold, design: .rounded))
                    .foregroundColor(Palette.accent)
            }
        }
    }

    @ViewBuilder
    private var listing: some View {
        switch content {
        case .signedOut:
            notice("Open Bably om aan te melden.")
        case .unreachable:
            notice("Geen verbinding.")
        case let .loaded(answer):
            let all = lines(answer)

            if all.isEmpty {
                notice(emptyText)
            } else {
                HStack(alignment: .top, spacing: 12) {
                    ForEach(columns(of: all), id: \.self) { column in
                        VStack(alignment: .leading, spacing: 4) {
                            ForEach(column, id: \.self) { line in
                                row(line)
                            }
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                    }
                }
            }
        }
    }

    private func columns(of all: [WidgetLine]) -> [[WidgetLine]] {
        let columnCount = family == .systemMedium && all.allSatisfy({ $0.detail == nil }) ? 2 : 1
        let shown = Array(all.prefix(Self.linesPerColumn * columnCount))

        return stride(from: 0, to: shown.count, by: Self.linesPerColumn).map {
            Array(shown[$0 ..< min($0 + Self.linesPerColumn, shown.count)])
        }
    }

    private func row(_ line: WidgetLine) -> some View {
        HStack(alignment: .firstTextBaseline, spacing: 6) {
            Text(line.text)
                .font(.system(size: 14, weight: .medium))
                .foregroundColor(line.isOverdue ? Palette.overdue : Palette.foreground)
                .lineLimit(1)

            if let detail = line.detail, family == .systemMedium {
                Spacer(minLength: 4)
                Text(detail)
                    .font(.system(size: 12))
                    .foregroundColor(Palette.muted)
                    .lineLimit(1)
            }
        }
    }

    private func notice(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 14))
            .foregroundColor(Palette.muted)
    }
}

private extension View {
    /// From iOS 17 the system draws the background and the margins of a widget itself.
    @ViewBuilder
    func bablyBackground(_ color: Color) -> some View {
        if #available(iOSApplicationExtension 17.0, *) {
            containerBackground(color, for: .widget)
        } else {
            padding(14).background(color)
        }
    }
}
