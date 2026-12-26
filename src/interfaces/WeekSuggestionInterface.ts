export interface SuggestedDishInterface {
    recipeIdentifier: string | null;
    name: string;
    eaterIdentifiers: string[];
    hasLeftover: boolean;
}

export interface WeekSuggestionInterface {
    days: {
        date: string;
        dishes: (SuggestedDishInterface & { leftoverOn: string | null })[];
    }[];
    alternatives: SuggestedDishInterface[];
}
