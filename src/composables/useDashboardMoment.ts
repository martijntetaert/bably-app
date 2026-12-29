import { computed, ComputedRef } from 'vue';
import { useNow } from '@vueuse/core';

export type DashboardMoment = 'morning' | 'day' | 'evening';

const NOON = 12;
const COOKING_TIME = 16;

export function momentAt(hour: number): DashboardMoment {
    if (hour < NOON) {
        return 'morning';
    }

    return hour < COOKING_TIME ? 'day' : 'evening';
}

export function useDashboardMoment(): ComputedRef<DashboardMoment> {
    const currentTime = useNow({ interval: 60_000 });

    return computed(() => momentAt(currentTime.value.getHours()));
}
