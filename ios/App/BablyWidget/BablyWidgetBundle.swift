import SwiftUI
import WidgetKit

@main
struct BablyWidgetBundle: WidgetBundle {
    var body: some Widget {
        ShoppingWidget()
        TasksWidget()
    }
}

struct ShoppingWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "be.bably.app.widget.shopping", provider: BablyProvider()) { entry in
            ListWidgetView(
                title: "Boodschappen",
                emptyText: "Je lijst is leeg.",
                link: "bably://shopping",
                content: entry.content,
                count: { $0.listCount },
                lines: { $0.listItems.map { WidgetLine(text: $0) } }
            )
        }
        .configurationDisplayName("Boodschappen")
        .description("Wat er nog op de lijst staat.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}

struct TasksWidget: Widget {
    var body: some WidgetConfiguration {
        StaticConfiguration(kind: "be.bably.app.widget.tasks", provider: BablyProvider()) { entry in
            ListWidgetView(
                title: "Vandaag te doen",
                emptyText: "Niets te doen vandaag.",
                link: "bably://tasks",
                content: entry.content,
                count: { $0.openTaskCount },
                lines: { $0.tasksToday.map { WidgetLine(text: $0.title, detail: $0.owner, isOverdue: $0.overdue) } }
            )
        }
        .configurationDisplayName("Vandaag te doen")
        .description("De taken van vandaag.")
        .supportedFamilies([.systemSmall, .systemMedium])
    }
}
