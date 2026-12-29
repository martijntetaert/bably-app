import Foundation

struct WidgetTask: Decodable, Hashable {
    let title: String
    let owner: String
    let overdue: Bool
}

struct WidgetAnswer: Decodable {
    let listCount: Int
    let listItems: [String]
    let openTaskCount: Int
    let tasksToday: [WidgetTask]

    static let sample = WidgetAnswer(
        listCount: 5,
        listItems: ["Melk", "Brood", "Boter", "Tomaten", "Koffie"],
        openTaskCount: 2,
        tasksToday: [
            WidgetTask(title: "Vuilnis buitenzetten", owner: "Martijn", overdue: false),
            WidgetTask(title: "Was ophangen", owner: "Elien", overdue: false),
        ]
    )
}

enum WidgetContent {
    case loaded(WidgetAnswer)
    case signedOut
    case unreachable
}

enum WidgetLoader {
    private static let timeout: TimeInterval = 6

    /// Without a connection the widget keeps showing the last answer instead of going blank.
    static func load() async -> WidgetContent {
        guard let token = WidgetSession.token,
              let apiUrl = WidgetSession.apiUrl,
              let url = URL(string: "\(apiUrl)/api/v1/widget")
        else {
            return .signedOut
        }

        var request = URLRequest(url: url, timeoutInterval: timeout)
        request.setValue("application/json", forHTTPHeaderField: "Accept")
        request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")

        guard let (data, response) = try? await URLSession.shared.data(for: request),
              let status = (response as? HTTPURLResponse)?.statusCode
        else {
            return fromLastAnswer()
        }

        if status == 401 {
            return .signedOut
        }

        guard status == 200, let answer = try? JSONDecoder().decode(WidgetAnswer.self, from: data) else {
            return fromLastAnswer()
        }

        WidgetSession.lastAnswer = data

        return .loaded(answer)
    }

    private static func fromLastAnswer() -> WidgetContent {
        guard let data = WidgetSession.lastAnswer,
              let answer = try? JSONDecoder().decode(WidgetAnswer.self, from: data)
        else {
            return .unreachable
        }

        return .loaded(answer)
    }
}
