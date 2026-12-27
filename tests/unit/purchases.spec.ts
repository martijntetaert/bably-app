import { describe, expect, it, vi } from 'vitest';
import { isProxy, ref } from 'vue';
import { Purchases } from '@revenuecat/purchases-capacitor';
import { buyPlus, manageSubscriptionUrlFor, PlusOffer } from '@/lib/purchases';

vi.mock('@revenuecat/purchases-capacitor', () => ({
    PACKAGE_TYPE: {},
    PURCHASES_ERROR_CODE: {},
    Purchases: { configure: vi.fn(), logIn: vi.fn(), purchasePackage: vi.fn() },
}));

describe('buyPlus', () => {
    it('hands the store the package itself, not a Vue proxy that iOS receives empty', async () => {
        const offers = ref([{ label: 'Per jaar', price: '€ 10', package: { identifier: '$rc_annual' } }]);

        await buyPlus('household', offers.value[0] as unknown as PlusOffer);

        const { aPackage } = vi.mocked(Purchases.purchasePackage).mock.calls[0][0];
        expect(isProxy(aPackage)).toBe(false);
        expect(aPackage.identifier).toBe('$rc_annual');
    });
});

describe('manageSubscriptionUrlFor', () => {
    it('sends an App Store subscription to Apple', () => {
        expect(manageSubscriptionUrlFor('app_store')).toBe('https://apps.apple.com/account/subscriptions');
    });

    it('sends a Google Play subscription to Play', () => {
        expect(manageSubscriptionUrlFor('play_store')).toContain('play.google.com/store/account/subscriptions');
    });
});
