package be.bably.app.widget;

import be.bably.app.R;
import java.util.List;

public class TasksWidgetProvider extends BablyWidgetProvider {
    @Override
    int title() {
        return R.string.widget_tasks_title;
    }

    @Override
    int emptyText() {
        return R.string.widget_tasks_empty;
    }

    @Override
    String link() {
        return "bably://tasks";
    }

    @Override
    int count(WidgetData data) {
        return data.openTaskCount;
    }

    @Override
    List<String> lines(WidgetData data) {
        return data.tasksToday;
    }
}
