<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { DateTime } from 'luxon';
import DrawerComponent from '@/components/drawer-component.vue';
import ButtonComponent from '@/components/button-component.vue';
import CheckboxComponent from '@/components/checkbox-component.vue';
import { meals } from '@/api/bably';
import { useToast } from '@/composables/useToast';
import { RecipeInterface } from '@/interfaces/RecipeInterface';

const props = defineProps<{
    date: string | null;
    recipes: RecipeInterface[];
}>();

const open = defineModel<boolean>('open', { required: true });

const emit = defineEmits<{
    planned: [];
    newRecipe: [];
}>();

const toast = useToast();
const search = ref('');
const isPlanning = ref(false);

// The recipe whose ingredients are being ticked off before it is planned.
const chosen = ref<RecipeInterface | null>(null);
const skipped = ref<string[]>([]);

const plain = (value: string): string => value.normalize('NFD').replace(/[̀-ͯ]/g, '').toLowerCase().trim();

const day = computed(() => (props.date ? DateTime.fromISO(props.date).setLocale('nl-BE').toFormat('cccc d MMMM') : ''));

const matches = computed(() => props.recipes.filter((recipe) => plain(recipe.name).includes(plain(search.value))));

watch(open, (isOpen) => {
    if (isOpen) {
        search.value = '';
        chosen.value = null;
    }
});

const choose = (recipe: RecipeInterface): void => {
    chosen.value = recipe;
    skipped.value = [];
};

const isOnList = (productIdentifier: string | undefined): boolean => !skipped.value.includes(productIdentifier ?? '');

const setOnList = (productIdentifier: string | undefined, onList: boolean | 'indeterminate'): void => {
    if (!productIdentifier) {
        return;
    }

    skipped.value = onList
        ? skipped.value.filter((identifier) => identifier !== productIdentifier)
        : [...skipped.value, productIdentifier];
};

const typedName = computed(() => search.value.trim());

const isRecipeName = computed(() => props.recipes.some((recipe) => plain(recipe.name) === plain(typedName.value)));

const plan = async (data: {
    recipeIdentifier?: string;
    name?: string;
    isEatingOut?: boolean;
    skippedProductIdentifiers?: string[];
}): Promise<void> => {
    if (props.date === null || isPlanning.value) {
        return;
    }

    isPlanning.value = true;

    try {
        await meals.plan({ eatenOn: props.date, ...data });
        open.value = false;
        emit('planned');
    } catch (error) {
        toast.failure(error);
    } finally {
        isPlanning.value = false;
    }
};
</script>
<template>
    <section class="section-portal-meals-meal-picker">
        <drawer-component
            v-model:open="open"
            :title="chosen ? 'Wat heb je al?' : 'Wat eten we?'"
            :description="chosen ? `${chosen.name} · ${day}` : day"
        >
            <div v-if="chosen" class="picker">
                <p class="hint">Vink uit wat je al in huis hebt, dan komt het niet op de lijst.</p>
                <ul class="checklist">
                    <li v-for="ingredient in chosen.ingredients" :key="ingredient.name">
                        <span v-if="ingredient.staple" class="from-stock">
                            <span class="name">{{ ingredient.name }}</span>
                            <span class="meta">uit je voorraad</span>
                        </span>
                        <checkbox-component
                            v-else
                            :model-value="isOnList(ingredient.productIdentifier)"
                            @update:model-value="setOnList(ingredient.productIdentifier, $event)"
                        >
                            <span class="line">
                                <span class="name">{{ ingredient.name }}</span>
                                <span class="amount">{{ ingredient.amount }}</span>
                            </span>
                        </checkbox-component>
                    </li>
                </ul>
                <button-component
                    :disabled="isPlanning"
                    @click="plan({ recipeIdentifier: chosen.identifier, skippedProductIdentifiers: skipped })"
                >
                    Plan in
                </button-component>
                <button-component variant="ghost" @click="chosen = null"> Terug </button-component>
            </div>
            <div v-else class="picker">
                <input
                    v-model="search"
                    class="search"
                    type="text"
                    placeholder="Zoek een recept of typ een gerecht…"
                    autocomplete="off"
                    aria-label="Recept zoeken"
                    enterkeyhint="go"
                    @keydown.enter.prevent="
                        matches[0] ? choose(matches[0]) : typedName && plan({ name: typedName })
                    "
                />
                <ul class="recipes">
                    <li v-for="recipe in matches" :key="recipe.identifier">
                        <button type="button" :disabled="isPlanning" @click="choose(recipe)">
                            <span class="what">
                                <span class="name">{{ recipe.name }}</span>
                                <span class="meta">
                                    Basis {{ recipe.baseServings }} · {{ recipe.ingredients.length }} ingrediënten
                                </span>
                            </span>
                            <span class="plan">Plan in</span>
                        </button>
                    </li>
                    <li v-if="typedName !== '' && !isRecipeName">
                        <button type="button" :disabled="isPlanning" @click="plan({ name: typedName })">
                            <span class="what">
                                <span class="name">‘{{ typedName }}’</span>
                                <span class="meta"> Zonder recept, er komt niets op de lijst </span>
                            </span>
                            <span class="plan">Plan in</span>
                        </button>
                    </li>
                    <li v-if="typedName === ''">
                        <button
                            type="button"
                            :disabled="isPlanning"
                            @click="plan({ name: 'Uit eten', isEatingOut: true })"
                        >
                            <span class="what">
                                <span class="name">Uit eten</span>
                                <span class="meta"> Er wordt niet gekookt, er komt niets op de lijst </span>
                            </span>
                            <span class="plan">Plan in</span>
                        </button>
                    </li>
                </ul>
                <p v-if="recipes.length === 0" class="hint">
                    Nog geen recepten. Maak er een, of typ hierboven een gerecht zonder recept.
                </p>
                <button-component variant="secondary" @click="emit('newRecipe')"> Nieuw recept </button-component>
            </div>
        </drawer-component>
    </section>
</template>
<style scoped>
@import '@css/pages/portal/meals/sections/meal-picker.css';
</style>
