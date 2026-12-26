<script setup lang="ts">
import { computed, ref } from 'vue';
import ConfirmDialogComponent from '@/components/confirm-dialog-component.vue';
import ListGroupComponent from '@/components/list-group-component.vue';
import ListRowComponent from '@/components/list-row-component.vue';
import SectionLabelComponent from '@/components/section-label-component.vue';
import { shopping } from '@/api/bably';
import { useToast } from '@/composables/useToast';
import { ProductInterface } from '@/interfaces/ProductInterface';
import { possibleDuplicates } from '@/lib/productSearch';

const props = defineProps<{
    products: ProductInterface[];
}>();

const emit = defineEmits<{
    changed: [];
}>();

const toast = useToast();

// The name bought most often stays; the other one is probably the slip.
const pairs = computed(() =>
    possibleDuplicates(props.products).map(([first, second]) =>
        (first.purchasesCount ?? 0) >= (second.purchasesCount ?? 0)
            ? { keep: first, remove: second }
            : { keep: second, remove: first }
    )
);

const chosen = ref<{ keep: ProductInterface; remove: ProductInterface } | null>(null);
const isConfirming = ref(false);
const isMerging = ref(false);

const askToMerge = (pair: { keep: ProductInterface; remove: ProductInterface }): void => {
    chosen.value = pair;
    isConfirming.value = true;
};

const swapNames = (): void => {
    if (chosen.value) {
        chosen.value = {
            keep: chosen.value.remove,
            remove: chosen.value.keep,
        };
    }
};

const merge = async (): Promise<void> => {
    if (!chosen.value) {
        return;
    }

    const { keep, remove } = chosen.value;
    isMerging.value = true;

    try {
        await shopping.mergeProduct(remove.identifier, keep.identifier);
        toast.success(`${remove.name} is samengevoegd met ${keep.name}.`);
        emit('changed');
    } catch (error) {
        toast.failure(error);
    } finally {
        isMerging.value = false;
        isConfirming.value = false;
    }
};
</script>
<template>
    <section class="section-portal-products-possible-duplicates">
        <template v-if="pairs.length > 0">
            <section-label-component>Mogelijke dubbels</section-label-component>
            <list-group-component>
                <list-row-component
                    v-for="pair in pairs"
                    :key="`${pair.keep.identifier}-${pair.remove.identifier}`"
                    :title="`${pair.remove.name} → ${pair.keep.name}`"
                    meta="Tik om samen te voegen"
                    grouped
                    clickable
                    @click="askToMerge(pair)"
                >
                    <template #trailing>
                        <i class="fa-solid fa-code-merge merge" aria-hidden="true"></i>
                    </template>
                </list-row-component>
            </list-group-component>
        </template>
        <confirm-dialog-component
            v-if="chosen"
            v-model:open="isConfirming"
            title="Samenvoegen?"
            :description="`${chosen.remove.name} gaat op in ${chosen.keep.name}: de lijst, de aankopen, de recepten, de barcodes en de plaats in de winkel. ${chosen.remove.name} verdwijnt.`"
            confirm-label="Samenvoegen"
            :secondary-label="`${chosen.remove.name} houden`"
            :processing="isMerging"
            @confirm="merge()"
            @secondary="swapNames()"
        />
    </section>
</template>
<style scoped>
@import '@css/pages/portal/products/sections/possible-duplicates.css';
</style>
