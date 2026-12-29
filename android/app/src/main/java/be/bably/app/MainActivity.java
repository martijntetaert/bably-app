package be.bably.app;

import android.os.Bundle;
import be.bably.app.widget.WidgetBridgePlugin;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    // Plugins that live in the app itself have to be known before the bridge starts.
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(WidgetBridgePlugin.class);
        super.onCreate(savedInstanceState);
    }
}
