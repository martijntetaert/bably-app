import { describe, expect, test } from 'vitest';
import { looksLikeSameName, possibleDuplicates } from '@/lib/productSearch';
import { ProductInterface } from '@/interfaces/ProductInterface';

const product = (name: string, microCategory: string): ProductInterface =>
    ({ name, microCategory } as ProductInterface);

describe('looksLikeSameName', () => {
    test.each([
        ['obergine', 'Aubergine'],
        ['Lasagna', 'Lasagne'],
        ['Rode wijn azijn', 'Rode wijnazijn'],
    ])('%s is %s', (first, second) => expect(looksLikeSameName(first, second)).toBe(true));

    test('one letter makes another product of a short name', () => {
        expect(looksLikeSameName('kaas', 'kaars')).toBe(false);
    });
});

test('duplicates are only looked for within a category', () => {
    const products = [
        product('Doeken', 'huishouden'),
        product('Koeken', 'koek'),
        product('Lasagna', 'pasta'),
        product('Lasagne', 'pasta'),
    ];

    expect(possibleDuplicates(products).map((pair) => pair.map(({ name }) => name))).toEqual([['Lasagna', 'Lasagne']]);
});

test('a misspelled product without a category is still found', () => {
    const products = [product('Aubergine', 'groenten'), { name: 'Obergine', microCategory: null } as ProductInterface];

    expect(possibleDuplicates(products)).toHaveLength(1);
});
