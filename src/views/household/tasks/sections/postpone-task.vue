<script setup lang="ts">
import { computed, ref } from 'vue';
import SectionLabelComponent from '@/components/section-label-component.vue';
import { tasks } from '@/api/bably';
import { useToast } from '@/composables/useToast';
import { TaskInterface } from '@/interfaces/TaskInterface';
import { now } from '@/composables/useDateTime';

const props = defineProps<{
    task: TaskInterface;
}>();

const emit = defineEmits<{
    postponed: [];
}>();

const toast = useToast();
const isPostponing = ref(false);

// Each day is offered once: on Friday the weekend is tomorrow, on Sunday next week is.
const options = computed(() => {
    const today = now();
    const saturday = today.startOf('week').plus({ days: 5 });
    const tomorrow = today.plus({ days: 1 });

    return [
        { label: 'Morgen', date: tomorrow },
        ...(today.weekday < 5 ? [{ label: 'Weekend', date: saturday }] : []),
        ...(today.weekday < 7
            ? [
                  {
                      label: 'Volgende week',
                      date: today.startOf('week').plus({ weeks: 1 }),
                  },
              ]
            : []),
    ].map(({ label, date }) => ({ label, dueOn: date.toISODate() ?? '' }));
});

const postpone = async (dueOn: string): Promise<void> => {
    isPostponing.value = true;

    try {
        await tasks.postpone(props.task.identifier, dueOn);
        emit('postponed');
    } catch (error) {
        toast.failure(error);
    } finally {
        isPostponing.value = false;
    }
};
</script>
<template>
    <section class="section-portal-household-tasks-postpone-task">
        <section-label-component>Uitstellen</section-label-component>
        <div class="options">
            <button
                v-for="option in options"
                :key="option.label"
                type="button"
                :disabled="isPostponing"
                @click="postpone(option.dueOn)"
            >
                {{ option.label }}
            </button>
        </div>
    </section>
</template>
<style scoped>
@import '@css/pages/portal/household/tasks/sections/postpone-task.css';
</style>
