import { Capacitor, registerPlugin } from '@capacitor/core';

interface WidgetBridgePlugin {
    setSession(options: { token: string; apiUrl: string }): Promise<void>;
    clearSession(): Promise<void>;
    reload(): Promise<void>;
}

const WidgetBridge = registerPlugin<WidgetBridgePlugin>('WidgetBridge');

const DEEP_LINKS: Record<string, string> = {
    shopping: '/tabs/shopping',
    tasks: '/tabs/household',
};

/**
 * The home screen widget fetches its own data, so all it needs from the app is who is
 * signed in and where the server lives.
 */
export async function shareSessionWithWidget(token: string | null, apiUrl: string): Promise<void> {
    if (!Capacitor.isNativePlatform()) {
        return;
    }

    const shared = token === null ? WidgetBridge.clearSession() : WidgetBridge.setSession({ token, apiUrl });

    await shared.catch(() => undefined);
}

export async function reloadWidget(): Promise<void> {
    if (Capacitor.isNativePlatform()) {
        await WidgetBridge.reload().catch(() => undefined);
    }
}

export function pathForWidgetLink(url: string): string | null {
    const match = /^bably:\/\/([a-z]+)/.exec(url);

    return match === null ? null : DEEP_LINKS[match[1]] ?? null;
}
