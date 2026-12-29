package be.bably.app.widget;

import android.content.Context;
import android.content.SharedPreferences;

/** What the app hands the widget: who is signed in, where the server lives, and the last answer it gave. */
final class WidgetSession {
    private static final String PREFERENCES = "bably_widget";
    private static final String TOKEN = "token";
    private static final String API_URL = "apiUrl";
    private static final String LAST_ANSWER = "lastAnswer";

    private final SharedPreferences preferences;

    WidgetSession(Context context) {
        preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    void store(String token, String apiUrl) {
        preferences.edit().putString(TOKEN, token).putString(API_URL, apiUrl).apply();
    }

    void clear() {
        preferences.edit().clear().apply();
    }

    boolean isSignedIn() {
        return token() != null && apiUrl() != null;
    }

    String token() {
        return preferences.getString(TOKEN, null);
    }

    String apiUrl() {
        return preferences.getString(API_URL, null);
    }

    void rememberAnswer(String json) {
        preferences.edit().putString(LAST_ANSWER, json).apply();
    }

    String lastAnswer() {
        return preferences.getString(LAST_ANSWER, null);
    }
}
