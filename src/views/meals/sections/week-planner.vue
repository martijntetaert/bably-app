<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { DateTime } from 'luxon';
import DrawerComponent from '@/components/drawer-component.vue';
import ButtonComponent from '@/components/button-component.vue';
import CheckboxComponent from '@/components/checkbox-component.vue';
import { meals } from '@/api/bably';
import { useToast } from '@/composables/useToast';
import { RecipeInterface } from '@/interfaces/RecipeInterface';
import { UserInterface } from '@/interfaces/UserInterface';
import { SuggestedDishInterface } from '@/interfaces/WeekSuggestionInterface';

type Row = SuggestedDishInterface & {
    date: string;
    leftoverOn: string | null;
};

const props = defineProps<{
    from: string;
    recipes: RecipeInterface[];
    members: UserInterface[];
}>();

const open = defineModel<boolean>('open', { required: true });

const emit = defineEmits<{
    planned: [];
}>();

const toast = useToast();
const rows = ref<Row[]>([]);
const alternatives = ref<SuggestedDishInterface[]>([]);
const isLoading = ref(false);
const hasFailed = ref(false);
const isCheckingGroceries = ref(false);
const isPlanning = ref(false);
const skipped = ref<string[]>([]);

const load = async (): Promise<void> => {
    rows.value = [];
    alternatives.value = [];
    skipped.value = [];
    isCheckingGroceries.value = false;
    hasFailed.value = false;
    isLoading.value = true;

    try {
        const week = await meals.suggestWeek(props.from);

        rows.value = week.days.flatMap((day) => day.dishes.map((dish) => ({ ...dish, date: day.date })));
        alternatives.value = week.alternatives;
    } catch {
        hasFailed.value = true;
    } finally {
        isLoading.value = false;
    }
};

watch(open, (isOpen) => {
    if (isOpen) {
        void load();
    }
});

const weekday = (date: string): string => DateTime.fromISO(date).setLocale('nl-BE').toFormat('ccc d');

const whoEats = (row: Row): string =>
    row.eaterIdentifiers.length === props.members.length
        ? 'Iedereen'
        : props.members
              .filter((member) => row.eaterIdentifiers.includes(member.identifier))
              .map((member) => member.displayName)
              .join(' en ');

// The dish that makes way joins the back of the queue, so going on comes round to it again.
const swap = (index: number): void => {
    const [next, ...others] = alternatives.value;
    const row = rows.value[index];

    if (!next || !row) {
        return;
    }

    alternatives.value = [
        ...others,
        {
            recipeIdentifier: row.recipeIdentifier,
            name: row.name,
            eaterIdentifiers: row.eaterIdentifiers,
            hasLeftover: row.hasLeftover,
        },
    ];
    rows.value[index] = {
        ...row,
        recipeIdentifier: next.recipeIdentifier,
        name: next.name,
        hasLeftover: next.hasLeftover,
    };
};

const leaveOut = (index: number): void => {
    rows.value.splice(index, 1);
};

const groceries = computed(() => {
    const chosen = new Set(rows.value.map((row) => row.recipeIdentifier));
    const byProduct = new Map<string, string>();

    props.recipes
        .filter((recipe) => chosen.has(recipe.identifier))
        .flatMap((recipe) => recipe.ingredients)
        .forEach((ingredient) => {
            if (ingredient.productIdentifier && !ingredient.staple) {
                byProduct.set(ingredient.productIdentifier, ingredient.name);
            }
        });

    return [...byProduct]
        .map(([identifier, name]) => ({ identifier, name }))
        .sort((a, b) => a.name.localeCompare(b.name, 'nl'));
});

const setOnList = (identifier: string, onList: boolean | 'indeterminate'): void => {
    skipped.value = onList ? skipped.value.filter((other) => other !== identifier) : [...skipped.value, identifier];
};

const plan = async (): Promise<void> => {
    isPlanning.value = true;

    try {
        await meals.planWeek(
            rows.value.map((row) => ({
                eatenOn: row.date,
                leftoverOn: row.leftoverOn,
                recipeIdentifier: row.recipeIdentifier,
                name: row.name,
                eaterIdentifiers: row.eaterIdentifiers,
            })),
            skipped.value
        );
        open.value = false;
        emit('planned');
    } catch (error) {
        toast.failure(error);
    } finally {
        isPlanning.value = false;
    }
};

const next = (): void => {
    if (groceries.value.length > 0) {
        isCheckingGroceries.value = true;

        return;
    }

    void plan();
};
</script>
<template>
    <section class="section-portal-meals-week-planner">
        <drawer-component
            v-model:open="open"
            :title="isCheckingGroceries ? 'Wat heb je al?' : 'Vul de week'"
            :description="
                isCheckingGroceries
                    ? 'Vink uit wat je al in huis hebt, dan komt het niet op de lijst.'
                    : 'Wat jullie vaak eten en al even niet meer aten. Er staat nog niets vast.'
            "
        >
            <div class="planner">
                <div v-if="isLoading" class="skeleton" aria-busy="true">
                    <div v-for="row in 5" :key="row"></div>
                </div>
                <template v-else-if="isCheckingGroceries">
                    <ul class="groceries">
                        <li v-for="product in groceries" :key="product.identifier">
                            <checkbox-component
                                :model-value="!skipped.includes(product.identifier)"
                                :label="`${product.name} op de lijst`"
                                @update:model-value="setOnList(product.identifier, $event)"
                            >
                                {{ product.name }}
                            </checkbox-component>
                        </li>
                    </ul>
                    <button-component :disabled="isPlanning" @click="plan()"> Plan de week in </button-component>
                    <button-component variant="ghost" @click="isCheckingGroceries = false"> Terug </button-component>
                </template>
                <template v-else-if="rows.length > 0">
                    <ul class="dishes">
                        <li v-for="(row, index) in rows" :key="index">
                            <span class="day">{{ weekday(row.date) }}</span>
                            <span class="what">
                                <span class="name">{{ row.name }}</span>
                                <span class="meta">{{ whoEats(row) }}</span>
                                <button
                                    v-if="row.leftoverOn"
                                    type="button"
                                    class="leftover"
                                    :aria-label="`Geen restje van ${row.name}`"
                                    @click="row.leftoverOn = null"
                                >
                                    + restje op {{ weekday(row.leftoverOn) }}
                                    <i class="fa-solid fa-xmark" aria-hidden="true"></i>
                                </button>
                            </span>
                            <button
                                v-if="alternatives.length > 0"
                                type="button"
                                class="action"
                                :aria-label="`Iets anders dan ${row.name}`"
                                @click="swap(index)"
                            >
                                <i class="fa-solid fa-arrows-rotate" aria-hidden="true"></i>
                            </button>
                            <button
                                type="button"
                                class="action"
                                :aria-label="`${row.name} niet plannen`"
                                @click="leaveOut(index)"
                            >
                                <i class="fa-solid fa-xmark" aria-hidden="true"></i>
                            </button>
                        </li>
                    </ul>
                    <button-component :disabled="isPlanning" @click="next()">
                        {{ groceries.length > 0 ? 'Verder' : 'Plan de week in' }}
                    </button-component>
                </template>
                <p v-else class="hint">
                    {{
                        hasFailed
                            ? 'Het voorstel kon niet geladen worden. Probeer het straks opnieuw.'
                            : 'Er is niets voor te stellen: alles staat al gepland, of Bably kent nog te weinig gerechten van jullie.'
                    }}
                </p>
            </div>
        </drawer-component>
    </section>
</template>
<style scoped>
@import '@css/pages/portal/meals/sections/week-planner.css';
</style>
