<script setup lang="ts">
import type { Transaction } from '~/composables/useFinance'

const { state, money, categoryById } = useFinance()

const modalOpen = ref(false)
const editing = ref<Transaction | null>(null)

const search = ref('')
const typeFilter = ref<'all' | 'expense' | 'income'>('all')
const categoryFilter = ref('all')
const monthFilter = ref(currentMonthKey())

const monthItems = computed(() => {
  const keys = [...new Set([currentMonthKey(), ...state.value.transactions.map(t => monthKey(t.date))])].sort().reverse()
  return [
    { label: 'Semua bulan', value: 'all' },
    ...keys.map(k => ({ label: new Date(`${k}-01`).toLocaleDateString('id-ID', { month: 'long', year: 'numeric' }), value: k }))
  ]
})

const categoryItems = computed(() => [
  { label: 'Semua kategori', value: 'all' },
  ...state.value.categories.map(c => ({ label: c.name, value: c.id, icon: c.icon }))
])

const filtered = computed(() =>
  state.value.transactions.filter((t) => {
    if (typeFilter.value !== 'all' && t.type !== typeFilter.value) return false
    if (categoryFilter.value !== 'all' && t.categoryId !== categoryFilter.value) return false
    if (monthFilter.value !== 'all' && monthKey(t.date) !== monthFilter.value) return false
    if (search.value) {
      const cat = categoryById(t.categoryId)
      const hay = `${cat?.name ?? ''} ${t.note ?? ''}`.toLowerCase()
      if (!hay.includes(search.value.toLowerCase())) return false
    }
    return true
  })
)

const totalIn = computed(() => filtered.value.filter(t => t.type === 'income').reduce((s, t) => s + t.amount, 0))
const totalOut = computed(() => filtered.value.filter(t => t.type === 'expense').reduce((s, t) => s + t.amount, 0))

function openAdd() {
  editing.value = null
  modalOpen.value = true
}
function openEdit(t: Transaction) {
  editing.value = t
  modalOpen.value = true
}
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <div>
        <h1 class="font-display text-2xl tracking-tight">Transaksi</h1>
        <p class="text-sm text-muted">Catat pengeluaran dan pemasukan.</p>
      </div>
      <UButton label="Tambah" icon="i-lucide-plus" @click="openAdd" />
    </div>

    <!-- Filters -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-3 mb-6">
      <UInput
        v-model="search"
        icon="i-lucide-search"
        placeholder="Cari catatan…"
        class="col-span-2 lg:col-span-1"
      />
      <USelect
        v-model="typeFilter"
        :items="[
          { label: 'Semua jenis', value: 'all' },
          { label: 'Pengeluaran', value: 'expense' },
          { label: 'Pemasukan', value: 'income' }
        ]"
      />
      <USelect v-model="categoryFilter" :items="categoryItems" />
      <USelect v-model="monthFilter" :items="monthItems" />
    </div>

    <!-- Summary -->
    <div class="grid grid-cols-3 gap-3 mb-6">
      <div class="card px-4 py-3">
        <p class="text-xs text-muted uppercase tracking-wider">Masuk</p>
        <p class="money font-display text-lg font-semibold text-primary mt-0.5">+{{ money(totalIn) }}</p>
      </div>
      <div class="card px-4 py-3">
        <p class="text-xs text-muted uppercase tracking-wider">Keluar</p>
        <p class="money font-display text-lg font-semibold mt-0.5">−{{ money(totalOut) }}</p>
      </div>
      <div class="card px-4 py-3">
        <p class="text-xs text-muted uppercase tracking-wider">Selisih</p>
        <p class="money font-display text-lg font-semibold mt-0.5" :class="totalIn - totalOut < 0 ? 'text-error' : ''">
          {{ money(totalIn - totalOut) }}
        </p>
      </div>
    </div>

    <TransactionList :transactions="filtered" show-wallet @edit="openEdit" />

    <TransactionModal v-model:open="modalOpen" :editing="editing" />
  </div>
</template>
