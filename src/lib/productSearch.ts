import { ProductInterface } from '@/interfaces/ProductInterface';

const plain = (value: string): string => value.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();

export const matchesSearch = (product: ProductInterface, search: string): boolean =>
    plain(product.name).includes(plain(search));

const SHORTEST_COMPARED = 5;

const LONG_NAME = 8;

const bare = (name: string): string =>
    plain(name)
        .replace(/œ/g, 'oe')
        .replace(/[^a-z0-9]/g, '');

const editDistance = (a: string, b: string): number => {
    let previous = Array.from({ length: b.length + 1 }, (_, index) => index);

    for (let row = 1; row <= a.length; row++) {
        const current = [row];

        for (let column = 1; column <= b.length; column++) {
            current[column] = Math.min(
                (previous[column] ?? 0) + 1,
                (current[column - 1] ?? 0) + 1,
                (previous[column - 1] ?? 0) + (a[row - 1] === b[column - 1] ? 0 : 1)
            );
        }

        previous = current;
    }

    return previous[b.length] ?? 0;
};

/**
 * Probably the same word typed differently: "obergine" and "aubergine". Short names are left
 * alone, because there one letter makes another product: "kaas" and "kaars".
 */
export const looksLikeSameName = (first: string, second: string): boolean => {
    const a = bare(first);
    const b = bare(second);
    const shortest = Math.min(a.length, b.length);

    return shortest >= SHORTEST_COMPARED && editDistance(a, b) <= (shortest >= LONG_NAME ? 2 : 1);
};

/**
 * A name Bably does not recognise has no category yet, and that is often just the misspelled one.
 */
const sharesCategory = (first: ProductInterface, second: ProductInterface): boolean =>
    !first.microCategory || !second.microCategory || first.microCategory === second.microCategory;

/**
 * Not across two categories, which keeps "doeken" and "koeken" apart.
 */
export const possibleDuplicates = (products: ProductInterface[]): [ProductInterface, ProductInterface][] =>
    products.flatMap((product, index) =>
        products
            .slice(index + 1)
            .filter((other) => sharesCategory(product, other) && looksLikeSameName(product.name, other.name))
            .map((other): [ProductInterface, ProductInterface] => [product, other])
    );
