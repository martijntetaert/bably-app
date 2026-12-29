package be.bably.app.widget;

import be.bably.app.R;
import java.util.List;

public class ShoppingWidgetProvider extends BablyWidgetProvider {
    @Override
    int title() {
        return R.string.widget_shopping_title;
    }

    @Override
    int emptyText() {
        return R.string.widget_shopping_empty;
    }

    @Override
    String link() {
        return "bably://shopping";
    }

    @Override
    int count(WidgetData data) {
        return data.listCount;
    }

    @Override
    List<String> lines(WidgetData data) {
        return data.listItems;
    }
}
