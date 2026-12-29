package be.bably.app.widget;

import android.content.Context;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

final class WidgetData {
    enum State {
        LOADED,
        SIGNED_OUT,
        UNREACHABLE,
    }

    private static final int TIMEOUT_MILLISECONDS = 6000;

    final State state;
    final int listCount;
    final List<String> listItems;
    final int openTaskCount;
    final List<String> tasksToday;

    private WidgetData(State state, int listCount, List<String> listItems, int openTaskCount, List<String> tasksToday) {
        this.state = state;
        this.listCount = listCount;
        this.listItems = listItems;
        this.openTaskCount = openTaskCount;
        this.tasksToday = tasksToday;
    }

    private static WidgetData without(State state) {
        return new WidgetData(state, 0, new ArrayList<>(), 0, new ArrayList<>());
    }

    /** Without a connection the widget keeps showing the last answer instead of going blank. */
    static WidgetData load(Context context) {
        WidgetSession session = new WidgetSession(context);

        if (!session.isSignedIn()) {
            return without(State.SIGNED_OUT);
        }

        try {
            String answer = fetch(session);

            if (answer == null) {
                return without(State.SIGNED_OUT);
            }

            session.rememberAnswer(answer);

            return parse(answer);
        } catch (IOException | JSONException failure) {
            return fromLastAnswer(session);
        }
    }

    private static WidgetData fromLastAnswer(WidgetSession session) {
        String answer = session.lastAnswer();

        if (answer == null) {
            return without(State.UNREACHABLE);
        }

        try {
            return parse(answer);
        } catch (JSONException failure) {
            return without(State.UNREACHABLE);
        }
    }

    /** @return the answer, or null when the server no longer accepts the token */
    private static String fetch(WidgetSession session) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(session.apiUrl() + "/api/v1/widget").openConnection();

        try {
            connection.setConnectTimeout(TIMEOUT_MILLISECONDS);
            connection.setReadTimeout(TIMEOUT_MILLISECONDS);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Authorization", "Bearer " + session.token());

            int status = connection.getResponseCode();

            if (status == HttpURLConnection.HTTP_UNAUTHORIZED) {
                return null;
            }

            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Unexpected status " + status);
            }

            return read(connection.getInputStream());
        } finally {
            connection.disconnect();
        }
    }

    private static String read(InputStream stream) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int length;

        while ((length = stream.read(buffer)) != -1) {
            bytes.write(buffer, 0, length);
        }

        return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
    }

    private static WidgetData parse(String answer) throws JSONException {
        JSONObject json = new JSONObject(answer);
        JSONArray items = json.getJSONArray("listItems");
        JSONArray tasks = json.getJSONArray("tasksToday");
        List<String> listItems = new ArrayList<>();
        List<String> tasksToday = new ArrayList<>();

        for (int index = 0; index < items.length(); index++) {
            listItems.add(items.getString(index));
        }

        for (int index = 0; index < tasks.length(); index++) {
            JSONObject task = tasks.getJSONObject(index);
            tasksToday.add(task.getString("title") + " · " + task.getString("owner"));
        }

        return new WidgetData(State.LOADED, json.getInt("listCount"), listItems, json.getInt("openTaskCount"), tasksToday);
    }
}
