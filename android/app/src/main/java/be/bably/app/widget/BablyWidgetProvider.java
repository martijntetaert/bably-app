package be.bably.app.widget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.TextUtils;
import android.widget.RemoteViews;
import be.bably.app.MainActivity;
import be.bably.app.R;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public abstract class BablyWidgetProvider extends AppWidgetProvider {
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    abstract int title();

    abstract int emptyText();

    abstract String link();

    abstract int count(WidgetData data);

    abstract List<String> lines(WidgetData data);

    static void refreshAll(Context context) {
        refresh(context, ShoppingWidgetProvider.class);
        refresh(context, TasksWidgetProvider.class);
    }

    private static void refresh(Context context, Class<? extends BablyWidgetProvider> provider) {
        int[] ids = AppWidgetManager.getInstance(context).getAppWidgetIds(new ComponentName(context, provider));

        if (ids.length == 0) {
            return;
        }

        context.sendBroadcast(
            new Intent(context, provider)
                .setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
        );
    }

    // The fetch may not run on the main thread, and a receiver is gone once onUpdate returns
    // unless it is told to wait.
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        PendingResult pending = goAsync();

        EXECUTOR.execute(() -> {
            try {
                manager.updateAppWidget(ids, render(context, WidgetData.load(context)));
            } finally {
                pending.finish();
            }
        });
    }

    private RemoteViews render(Context context, WidgetData data) {
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.widget_list);
        boolean isLoaded = data.state == WidgetData.State.LOADED;

        views.setTextViewText(R.id.widget_title, context.getString(title()));
        views.setTextViewText(R.id.widget_count, isLoaded ? String.valueOf(count(data)) : "");
        views.setTextViewText(R.id.widget_lines, body(context, data));
        views.setOnClickPendingIntent(R.id.widget_root, opensApp(context));

        return views;
    }

    private String body(Context context, WidgetData data) {
        if (data.state == WidgetData.State.SIGNED_OUT) {
            return context.getString(R.string.widget_signed_out);
        }

        if (data.state == WidgetData.State.UNREACHABLE) {
            return context.getString(R.string.widget_unreachable);
        }

        List<String> lines = lines(data);

        return lines.isEmpty() ? context.getString(emptyText()) : TextUtils.join("\n", lines);
    }

    private PendingIntent opensApp(Context context) {
        Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse(link()), context, MainActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        return PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
