<script setup lang="ts">
import { computed } from 'vue';
import PortletComponent from '@/components/portlet-component.vue';
import { MealInterface } from '@/interfaces/MealInterface';

const props = defineProps<{
    meals: MealInterface[];
    isEvening: boolean;
}>();

const photoUrl = computed(() =>
    props.isEvening ? props.meals.find((meal) => meal.photoUrl !== null)?.photoUrl ?? null : null
);

const canCook = (meal: MealInterface): boolean => props.isEvening && meal.steps.length > 0;

const whoEats = (meal: MealInterface): string => {
    const names = meal.eaters.map((eater) => eater.displayName).join(' en ');
    const count = `${meal.eaterCount} ${meal.eaterCount === 1 ? 'eter' : 'eters'}`;

    return names === '' ? count : `${names} · ${count}`;
};
</script>
<template>
    <section class="section-portal-dashboard-today-meal">
        <portlet-component
            color="dark"
            :class="{ 'has-photo': photoUrl !== null }"
            :style="photoUrl === null ? undefined : { '--photo': `url(${photoUrl})` }"
        >
            <template #content>
                <router-link class="tonight" to="/tabs/meals">
                    <div class="label">Vanavond eten</div>
                    <template v-if="meals.length === 0">
                        <div class="meal">Nog niets gepland</div>
                        <div class="for">Tik om iets op het weekmenu te zetten</div>
                    </template>
                </router-link>
                <div v-for="meal in meals" :key="meal.identifier" class="dish">
                    <router-link class="what" to="/tabs/meals">
                        <div class="meal">{{ meal.name }}</div>
                        <div class="for">{{ whoEats(meal) }}</div>
                    </router-link>
                    <router-link
                        v-if="canCook(meal)"
                        class="cook"
                        :to="{ path: '/tabs/meals', query: { cook: meal.identifier } }"
                    >
                        <i class="fa-solid fa-fire-burner" aria-hidden="true"></i>
                        Start koken
                    </router-link>
                </div>
            </template>
        </portlet-component>
    </section>
</template>
<style scoped>
@import '@css/pages/portal/dashboard/sections/today-meal.css';
</style>
