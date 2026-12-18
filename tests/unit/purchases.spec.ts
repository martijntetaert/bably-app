import { describe, expect, it } from 'vitest';
import { manageSubscriptionUrlFor } from '@/lib/purchases';

describe('manageSubscriptionUrlFor', () => {
    it('sends an App Store subscription to Apple', () => {
        expect(manageSubscriptionUrlFor('app_store')).toBe('https://apps.apple.com/account/subscriptions');
    });

    it('sends a Google Play subscription to Play', () => {
        expect(manageSubscriptionUrlFor('play_store')).toContain('play.google.com/store/account/subscriptions');
    });
});
