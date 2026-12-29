import { describe, expect, it } from 'vitest';
import { pathForWidgetLink } from '@/lib/widget';

describe('pathForWidgetLink', () => {
    it('opens the list and the tasks from their widget', () => {
        expect(pathForWidgetLink('bably://shopping')).toBe('/tabs/shopping');
        expect(pathForWidgetLink('bably://tasks')).toBe('/tabs/household');
    });

    it('ignores a link it does not know', () => {
        expect(pathForWidgetLink('bably://settings')).toBeNull();
        expect(pathForWidgetLink('https://bably.be/shopping')).toBeNull();
    });
});
