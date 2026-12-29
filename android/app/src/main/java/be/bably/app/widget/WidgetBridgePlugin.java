package be.bably.app.widget;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "WidgetBridge")
public class WidgetBridgePlugin extends Plugin {

    @PluginMethod
    public void setSession(PluginCall call) {
        String token = call.getString("token");
        String apiUrl = call.getString("apiUrl");

        if (token == null || apiUrl == null) {
            call.reject("token and apiUrl are required");
            return;
        }

        new WidgetSession(getContext()).store(token, apiUrl);
        BablyWidgetProvider.refreshAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void clearSession(PluginCall call) {
        new WidgetSession(getContext()).clear();
        BablyWidgetProvider.refreshAll(getContext());
        call.resolve();
    }

    @PluginMethod
    public void reload(PluginCall call) {
        BablyWidgetProvider.refreshAll(getContext());
        call.resolve();
    }
}
