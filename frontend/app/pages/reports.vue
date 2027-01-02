<script setup lang="ts">
const { state, categoryById, money } = useFinance()

const monthTx = computed(() =>
  state.value.transactions.filter(t => monthKey(t.date) === currentMonthKey())
)

const expenseByCategory = computed(() => {
  const sums = new Map<string, number>()
  for (const t of monthTx.value) {
    if (t.type !== 'expense') continue
    sums.set(t.categoryId, (sums.get(t.categoryId) ?? 0) + t.amount)
  }
  return [...sums.entries()]
    .map(([id, total]) => ({ cat: categoryById(id), total }))
    .sort((a, b) => b.total - a.total)
})

const totalExpense = computed(() => expenseByCategory.value.reduce((s, c) => s + c.total, 0))

// Donut chart geometry
const RADIUS = 15.9155
let offset = 25
const arcs = computed(() => {
  offset = 25
  return expenseByCategory.value.map((c) => {
    const pct = totalExpense.value > 0 ? (c.total / totalExpense.value) * 100 : 0
    const arc = { ...c, pct, dasharray: `${pct} ${100 - pct}`, dashoffset: offset }
    offset -= pct
    return arc
  })
})

// Last 6 months trend
const trend = computed(() => {
  const months: { key: string; label: string; income: number; expense: number }[] = []
  const now = new Date()
  for (let i = 5; i >= 0; i--) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1)
    months.push({
      key: `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`,
      label: d.toLocaleDateString('id-ID', { month: 'short' }),
      income: 0,
      expense: 0
    })
  }
  for (const t of state.value.transactions) {
    const m = months.find(m => m.key === monthKey(t.date))
    if (!m) continue
    if (t.type === 'income') m.income += t.amount
    else m.expense += t.amount
  }
  return months
})

const maxTrend = computed(() => Math.max(...trend.value.flatMap(m => [m.income, m.expense]), 1))

const walletTotals = computed(() =>
  state.value.wallets.map((w) => {
    const delta = state.value.transactions
      .filter(t => t.walletId === w.id)
      .reduce((s, t) => s + (t.type === 'income' ? t.amount : -t.amount), 0)
    return { wallet: w, balance: w.initial + delta }
  })
)
</script>

<template>
  <div>
    <div class="mb-6">
      <h1 class="font-display text-2xl tracking-tight">Laporan</h1>
      <p class="text-sm text-muted">Ke mana uangmu pergi bulan ini.</p>
    </div>

    <div class="grid lg:grid-cols-2 gap-6 mb-6">
      <!-- Donut -->
      <div class="card p-6">
        <h2 class="font-semibold mb-4">Pengeluaran per kategori</h2>
        <div class="flex flex-col sm:flex-row items-center gap-6">
          <div class="relative shrink-0">
            <svg viewBox="0 0 42 42" class="size-40 -rotate-90">
              <circle cx="21" cy="21" :r="RADIUS" fill="none" stroke="currentColor" class="text-elevated" stroke-width="5" />
              <circle
                v-for="a in arcs"
                :key="a.cat?.id"
                cx="21"
                cy="21"
                :r="RADIUS"
                fill="none"
                :stroke="a.cat?.color"
                stroke-width="5"
                :stroke-dasharray="a.dasharray"
                :stroke-dashoffset="a.dashoffset"
                stroke-linecap="butt"
              />
            </svg>
            <div class="absolute inset-0 flex flex-col items-center justify-center">
              <p class="text-xs text-muted">Total keluar</p>
              <p class="money text-sm font-bold">
                {{ state.privateMode ? '••••' : formatCompact(totalExpense) }}
              </p>
            </div>
          </div>
          <ul class="flex-1 w-full flex flex-col gap-2">
            <li v-for="a in arcs" :key="a.cat?.id" class="flex items-center gap-2.5 text-sm">
              <IconChip
                :icon="a.cat?.icon ?? 'i-lucide-circle'"
                :color="a.cat?.color ?? '#94a3b8'"
                box="size-7"
                icon-size="size-4"
              />
              <span class="flex-1 truncate">{{ a.cat?.name }}</span>
              <span class="money text-xs text-muted">{{ Math.round(a.pct) }}%</span>
            </li>
            <p v-if="!arcs.length" class="text-sm text-muted">Belum ada pengeluaran bulan ini.</p>
          </ul>
        </div>
      </div>

      <!-- Trend -->
      <div class="card p-6">
        <h2 class="font-semibold mb-4">Tren 6 bulan</h2>
        <div class="flex items-end justify-between gap-3 h-48">
          <div v-for="m in trend" :key="m.key" class="flex-1 flex flex-col items-center gap-2 h-full">
            <div class="flex items-end gap-1 w-full flex-1">
              <div
                class="flex-1 bg-primary/80 rounded-t-sm min-h-[2px] transition-all"
                :style="{ height: ((m.income / maxTrend) * 100) + '%' }"
                :title="state.privateMode ? 'Masuk ••••' : 'Masuk ' + formatIDR(m.income)"
              />
              <div
                class="flex-1 bg-error/70 rounded-t-sm min-h-[2px] transition-all"
                :style="{ height: ((m.expense / maxTrend) * 100) + '%' }"
                :title="state.privateMode ? 'Keluar ••••' : 'Keluar ' + formatIDR(m.expense)"
              />
            </div>
            <span class="text-[10px] text-muted">{{ m.label }}</span>
          </div>
        </div>
        <div class="flex gap-4 mt-4 text-xs text-muted">
          <span class="flex items-center gap-1.5"><span class="size-2.5 rounded-sm bg-primary/80" /> Masuk</span>
          <span class="flex items-center gap-1.5"><span class="size-2.5 rounded-sm bg-error/70" /> Keluar</span>
        </div>
      </div>
    </div>

    <!-- Wallets -->
    <div class="card p-6">
      <h2 class="font-semibold mb-4">Saldo per dompet</h2>
      <div class="grid sm:grid-cols-3 gap-4">
        <div v-for="w in walletTotals" :key="w.wallet.id" class="flex items-center gap-3 rounded-xl bg-muted/40 px-4 py-3.5">
          <IconChip
            :icon="w.wallet.icon"
            color="#12715a"
            box="size-10"
            icon-size="size-5"
          />
          <div>
            <p class="text-sm text-muted">{{ w.wallet.name }}</p>
            <p class="money font-display text-lg font-semibold">{{ money(w.balance) }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
