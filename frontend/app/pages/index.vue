<script setup lang="ts">
import type { Transaction } from '~/composables/useFinance'

const { state, money, categoryById } = useFinance()

const modalOpen = ref(false)
const editing = ref<Transaction | null>(null)
const monthLabel = new Date().toLocaleDateString('id-ID', { month: 'long', year: 'numeric' })

const monthTx = computed(() =>
  state.value.transactions.filter(t => monthKey(t.date) === currentMonthKey())
)

const totalIncome = computed(() =>
  monthTx.value.filter(t => t.type === 'income').reduce((s, t) => s + t.amount, 0)
)
const totalExpense = computed(() =>
  monthTx.value.filter(t => t.type === 'expense').reduce((s, t) => s + t.amount, 0)
)
const net = computed(() => totalIncome.value - totalExpense.value)

const walletBalance = computed(() =>
  state.value.wallets.reduce((sum, w) => {
    const tx = state.value.transactions.filter(t => t.walletId === w.id)
    const delta = tx.reduce((s, t) => s + (t.type === 'income' ? t.amount : -t.amount), 0)
    return sum + w.initial + delta
  }, 0)
)

const budgetCards = computed(() =>
  state.value.budgets.map(b => {
    const cat = categoryById(b.categoryId)
    const spent = monthTx.value
      .filter(t => t.type === 'expense' && t.categoryId === b.categoryId)
      .reduce((s, t) => s + t.amount, 0)
    return { ...b, cat, spent, pct: Math.min(100, Math.round((spent / b.limit) * 100)) }
  }).sort((a, b) => b.pct - a.pct)
)

const recent = computed(() =>
  [...state.value.transactions]
    .sort((a, b) => b.date.localeCompare(a.date))
    .slice(0, 5)
)

function openEdit(t: Transaction) {
  editing.value = t
  modalOpen.value = true
}
</script>

<template>
  <div>
    <!-- Hero -->
    <section class="hero rise rise-1 rounded-3xl p-6 sm:p-8 mb-8">
      <div class="relative z-10">
        <div class="flex items-center justify-between gap-3">
          <p class="text-sm text-white/80">Total saldo semua dompet</p>
          <span class="rounded-full bg-white/15 px-3 py-1 text-xs font-medium text-white/90">{{ monthLabel }}</span>
        </div>
        <p class="money font-display text-4xl sm:text-5xl font-semibold tracking-tight mt-3">
          {{ money(walletBalance) }}
        </p>
        <div class="flex flex-wrap gap-x-10 gap-y-4 mt-8">
          <div>
            <p class="text-xs uppercase tracking-wider text-white/60">Masuk</p>
            <p class="money text-lg font-semibold">+{{ money(totalIncome) }}</p>
          </div>
          <div>
            <p class="text-xs uppercase tracking-wider text-white/60">Keluar</p>
            <p class="money text-lg font-semibold">−{{ money(totalExpense) }}</p>
          </div>
          <div>
            <p class="text-xs uppercase tracking-wider text-white/60">Selisih</p>
            <p class="money text-lg font-semibold" :class="net < 0 ? 'text-[#ffd0c6]' : ''">
              {{ money(net) }}
            </p>
          </div>
        </div>
      </div>
    </section>

    <div class="grid lg:grid-cols-3 gap-8">
      <!-- Recent transactions -->
      <section class="rise rise-2 lg:col-span-2">
        <div class="flex items-center justify-between mb-4">
          <h2 class="font-display text-xl tracking-tight">Transaksi terbaru</h2>
          <UButton to="/transactions" label="Lihat semua" variant="link" trailing-icon="i-lucide-arrow-right" />
        </div>
        <TransactionList :transactions="recent" @edit="openEdit" />
      </section>

      <div class="flex flex-col gap-8">
        <!-- Budgets -->
        <section class="rise rise-3">
          <div class="flex items-center justify-between mb-4">
            <h2 class="font-display text-xl tracking-tight">Anggaran</h2>
            <UButton to="/budgets" label="Atur" variant="link" />
          </div>
          <div class="card divide-y divide-default overflow-hidden">
            <div v-for="b in budgetCards" :key="b.id" class="flex items-center gap-3 px-4 py-3">
              <IconChip
                :icon="b.cat?.icon ?? 'i-lucide-circle'"
                :color="b.cat?.color ?? '#94a3b8'"
                box="size-9"
                icon-size="size-4.5"
              />
              <div class="min-w-0 flex-1">
                <div class="flex items-center justify-between text-sm mb-1.5">
                  <span class="font-medium truncate">{{ b.cat?.name }}</span>
                  <span class="money text-xs text-muted">{{ state.privateMode ? '••••' : `${formatCompact(b.spent)}/${formatCompact(b.limit)}` }}</span>
                </div>
                <UProgress
                  :model-value="b.pct"
                  :color="b.pct >= 90 ? 'error' : b.pct >= 75 ? 'warning' : 'primary'"
                  size="sm"
                />
              </div>
            </div>
            <p v-if="!budgetCards.length" class="px-4 py-6 text-center text-sm text-muted">Belum ada anggaran.</p>
          </div>
        </section>

        <!-- Goals -->
        <section class="rise rise-4">
          <div class="flex items-center justify-between mb-4">
            <h2 class="font-display text-xl tracking-tight">Tujuan</h2>
            <UButton to="/goals" label="Atur" variant="link" />
          </div>
          <div class="card divide-y divide-default overflow-hidden">
            <NuxtLink
              v-for="g in state.goals"
              :key="g.id"
              to="/goals"
              class="flex items-center gap-3 px-4 py-3 transition-colors hover:bg-muted/40"
            >
              <IconChip
                :icon="g.icon"
                color="#12715a"
                box="size-9"
                icon-size="size-4.5"
              />
              <div class="min-w-0 flex-1">
                <div class="flex items-center justify-between text-sm mb-1.5">
                  <span class="font-medium truncate">{{ g.name }}</span>
                  <span class="money text-xs text-muted">{{ Math.round((g.saved / g.target) * 100) }}%</span>
                </div>
                <UProgress :model-value="Math.round((g.saved / g.target) * 100)" size="sm" />
              </div>
            </NuxtLink>
            <p v-if="!state.goals.length" class="px-4 py-6 text-center text-sm text-muted">
              Belum ada tujuan.
            </p>
          </div>
        </section>
      </div>
    </div>

    <TransactionModal v-model:open="modalOpen" :editing="editing" />
  </div>
</template>
