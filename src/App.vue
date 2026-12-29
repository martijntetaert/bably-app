<script setup lang="ts">
import { onMounted } from 'vue';
import { IonApp, IonRouterOutlet } from '@ionic/vue';
import { Toaster } from 'vue-sonner';
import { App as CapacitorApp } from '@capacitor/app';
import { Capacitor } from '@capacitor/core';
import { SplashScreen } from '@capacitor/splash-screen';
import { StatusBar, Style } from '@capacitor/status-bar';
import { whenPlusRequired, whenUnauthenticated } from '@/api/client';
import { profile } from '@/api/bably';
import PlusPaywallComponent from '@/components/plus-paywall-component.vue';
import { usePlus } from '@/composables/usePlus';
import { usePush } from '@/composables/usePush';
import { useSession } from '@/composables/useSession';
import { pathForWidgetLink, reloadWidget } from '@/lib/widget';
import router from '@/router';

// Clears the tab bar and the action bar above it, which is where the eye already is.
const toastOffset = {
    bottom: 'calc(3.75rem + max(0.5rem, env(safe-area-inset-bottom)) + 9rem)',
    left: '0.875rem',
    right: '0.875rem',
};

const session = useSession();
const push = usePush();
const plus = usePlus();

whenUnauthenticated(async () => {
    await session.forget();
    await router.replace('/login');
});

// The free month or a subscription may have run out since the profile was loaded.
whenPlusRequired(() => {
    void session.refreshProfile().catch(() => undefined);
    plus.showPaywall();
});

/**
 * "Vandaag" on the server follows the phone, so a trip abroad does not shift the day.
 */
const syncTimezone = async (): Promise<void> => {
    const timezone = Intl.DateTimeFormat().resolvedOptions().timeZone;

    if (session.isVerified.value && timezone !== undefined) {
        await profile.updateTimezone(timezone).catch(() => undefined);
    }
};

const openWidgetLink = (url: string | undefined): void => {
    const path = url === undefined ? null : pathForWidgetLink(url);

    if (path !== null) {
        void router.replace(path);
    }
};

onMounted(async () => {
    if (Capacitor.isNativePlatform()) {
        const dark = window.matchMedia('(prefers-color-scheme: dark)').matches;
        await StatusBar.setStyle({ style: dark ? Style.Dark : Style.Light }).catch(() => undefined);
        await SplashScreen.hide();

        // The widget is what someone sees next, so it catches up with what was just changed.
        CapacitorApp.addListener('pause', () => void reloadWidget());
        CapacitorApp.addListener('appUrlOpen', ({ url }) => openWidgetLink(url));
        openWidgetLink((await CapacitorApp.getLaunchUrl())?.url);

        CapacitorApp.addListener('backButton', ({ canGoBack }) => {
            if (!canGoBack) {
                CapacitorApp.minimizeApp();
            }
        });
    }

    if (session.isVerified.value) {
        await push.resume();
        await syncTimezone();
    }
});
</script>
<template>
    <ion-app>
        <ion-router-outlet />
        <plus-paywall-component v-model:open="plus.isPaywallOpen.value" />
        <Toaster
            position="bottom-center"
            :offset="toastOffset"
            :mobile-offset="toastOffset"
            :toast-options="{ unstyled: true, class: 'portal-toast' }"
        />
    </ion-app>
</template>
