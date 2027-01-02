<script setup lang="ts">
const { state, setBudget, money } = useFinance()

const monthTx = computed(() =>
  state.value.transactions.filter(t => t.type === 'expense' && monthKey(t.date) === currentMonthKey())
)

const cards = computed(() =>
  state.value.categories
    .filter(c => c.type === 'expense' && c.id !== 'cat-savings')
    .map((cat) => {
      const budget = state.value.budgets.find(b => b.categoryId === cat.id)
      const spent = monthTx.value
        .filter(t => t.categoryId === cat.id)
        .reduce((s, t) => s + t.amount, 0)
      const limit = budget?.limit ?? 0
      return {
        cat,
        limit,
        spent,
        pct: limit > 0 ? Math.min(100, Math.round((spent / limit) * 100)) : 0,
        hasBudget: !!budget
      }
    })
    .sort((a, b) => (b.hasBudget ? 1 : 0) - (a.hasBudget ? 1 : 0) || b.spent - a.spent)
)

const editing = ref<{ categoryId: string; limit: number } | null>(null)
const editValue = ref(0)

function startEdit(categoryId: string, currentLimit: number) {
  editing.value = { categoryId, limit: currentLimit }
  editValue.value = currentLimit
}
function saveEdit() {
  if (!editing.value) return
  setBudget(editing.value.categoryId, Math.max(0, Number(editValue.value)))
  editing.value = null
}
</script>

<template>
  <div>
    <div class="mb-6">
      <h1 class="font-display text-2xl tracking-tight">Anggaran</h1>
      <p class="text-sm text-muted">Batas belanja per kategori bulan ini.</p>
    </div>

    <div class="grid sm:grid-cols-2 gap-4">
      <div
        v-for="c in cards"
        :key="c.cat.id"
        class="card card-hover overflow-hidden"
        :style="{ borderTop: `3px solid ${c.cat.color}` }"
      >
        <div class="p-5">
          <div class="flex items-center gap-3 mb-4">
            <IconChip
              :icon="c.cat.icon"
              :color="c.cat.color"
              box="size-10"
              icon-size="size-5"
            />
            <div class="flex-1 min-w-0">
              <p class="font-medium truncate">{{ c.cat.name }}</p>
              <p class="text-xs text-muted">
                {{ c.hasBudget ? c.pct + '% terpakai' : 'Belum ada batas' }}
              </p>
            </div>
            <UButton
              :label="c.hasBudget ? 'Ubah' : 'Atur'"
              variant="ghost"
              size="xs"
              @click="startEdit(c.cat.id, c.limit)"
            />
          </div>

          <UProgress
            :model-value="c.pct"
            :color="c.pct >= 90 ? 'error' : c.pct >= 75 ? 'warning' : 'primary'"
            size="sm"
          />
          <p class="money text-xs text-muted mt-2">
            <template v-if="c.hasBudget">
              {{ money(c.spent) }} dari {{ money(c.limit) }}
            </template>
            <template v-else>
              Terpakai {{ money(c.spent) }} bulan ini
            </template>
          </p>

          <!-- Inline editor -->
          <div v-if="editing?.categoryId === c.cat.id" class="flex gap-2 mt-3">
            <UInputNumber v-model="editValue" :min="0" :step="100_000" class="flex-1" />
            <UButton label="Simpan" @click="saveEdit" />
          </div>
        </div>
      </div>
    </div>

    <p v-if="!cards.length" class="text-center text-sm text-muted py-10">Belum ada kategori.</p>
  </div>
</template>
