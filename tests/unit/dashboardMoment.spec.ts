import { describe, expect, it } from 'vitest';
import { momentAt } from '@/composables/useDashboardMoment';

describe('momentAt', () => {
    it('calls it morning until noon', () => {
        expect(momentAt(0)).toBe('morning');
        expect(momentAt(11)).toBe('morning');
    });

    it('calls it day between noon and cooking time', () => {
        expect(momentAt(12)).toBe('day');
        expect(momentAt(15)).toBe('day');
    });

    it('calls it evening from cooking time on', () => {
        expect(momentAt(16)).toBe('evening');
        expect(momentAt(23)).toBe('evening');
    });
});
