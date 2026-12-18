export interface IngredientLineInterface {
    name: string;
    amount: string;
    productIdentifier?: string;
    staple?: boolean;
    /** In the house already for this meal, so it stays off the list. */
    skipped?: boolean;
    /** Set for what one meal needs on top of its recipe. */
    extraIdentifier?: string | null;
}
