<script setup lang="ts">
import type { Transaction } from '~/composables/useFinance'

const props = defineProps<{
  transactions: Transaction[]
  showWallet?: boolean
}>()

const emit = defineEmits<{
  (e: 'edit', transaction: Transaction): void
}>()

const { deleteTransaction, money, categoryById, walletById } = useFinance()

const grouped = computed(() => {
  const map = new Map<string, Transaction[]>()
  for (const t of [...props.transactions].sort((a, b) => b.date.localeCompare(a.date))) {
    const list = map.get(t.date) ?? []
    list.push(t)
    map.set(t.date, list)
  }
  return [...map.entries()]
})
</script>

<template>
  <div class="flex flex-col gap-6">
    <div v-for="[date, items] in grouped" :key="date">
      <p class="text-xs font-semibold text-dimmed uppercase tracking-wider mb-2 px-1">
        {{ formatDate(date) }}
      </p>
      <div class="card divide-y divide-default overflow-hidden">
        <div
          v-for="t in items"
          :key="t.id"
          class="flex items-center gap-3 px-4 py-3.5 transition-colors hover:bg-muted/40"
        >
          <IconChip
            :icon="categoryById(t.categoryId)?.icon ?? 'i-lucide-circle'"
            :color="categoryById(t.categoryId)?.color ?? '#94a3b8'"
            box="size-10"
            icon-size="size-5"
          />

          <div class="min-w-0 flex-1">
            <p class="truncate text-sm font-medium text-default">
              {{ categoryById(t.categoryId)?.name }}
            </p>
            <p class="truncate text-xs text-muted">
              {{ t.note || walletById(t.walletId)?.name }}
              <template v-if="showWallet && t.note">
                · {{ walletById(t.walletId)?.name }}
              </template>
            </p>
          </div>

          <p
            class="money text-sm font-semibold whitespace-nowrap"
            :class="t.type === 'income' ? 'text-primary' : 'text-default'"
          >
            {{ t.type === 'income' ? '+' : '−' }}{{ money(t.amount) }}
          </p>

          <UDropdownMenu :items="[
            { label: 'Ubah', icon: 'i-lucide-pencil', onSelect: () => emit('edit', t) },
            { label: 'Hapus', icon: 'i-lucide-trash-2', color: 'error', onSelect: () => deleteTransaction(t.id) }
          ]">
            <UButton icon="i-lucide-ellipsis-vertical" color="neutral" variant="ghost" aria-label="Menu transaksi" />
          </UDropdownMenu>
        </div>
      </div>
    </div>

    <p v-if="!transactions.length" class="text-center text-sm text-muted py-10">
      Belum ada transaksi.
    </p>
  </div>
</template>
