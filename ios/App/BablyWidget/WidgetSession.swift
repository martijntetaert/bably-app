import Foundation

/// What the app hands the widget: who is signed in, where the server lives, and the last answer it gave.
/// An extension cannot read the app's own storage, so this lives in the group both belong to.
enum WidgetSession {
    static let appGroup = "group.be.bably.app"

    private static let tokenKey = "token"
    private static let apiUrlKey = "apiUrl"
    private static let lastAnswerKey = "lastAnswer"

    private static var defaults: UserDefaults? {
        UserDefaults(suiteName: appGroup)
    }

    static var token: String? {
        defaults?.string(forKey: tokenKey)
    }

    static var apiUrl: String? {
        defaults?.string(forKey: apiUrlKey)
    }

    static var lastAnswer: Data? {
        get { defaults?.data(forKey: lastAnswerKey) }
        set { defaults?.set(newValue, forKey: lastAnswerKey) }
    }

    static func store(token: String, apiUrl: String) {
        defaults?.set(token, forKey: tokenKey)
        defaults?.set(apiUrl, forKey: apiUrlKey)
    }

    static func clear() {
        [tokenKey, apiUrlKey, lastAnswerKey].forEach { defaults?.removeObject(forKey: $0) }
    }
}
