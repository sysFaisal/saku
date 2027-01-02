<script setup lang="ts">
const { state, addGoal, depositGoal, deleteGoal, money } = useFinance()

const showForm = ref(false)
const name = ref('')
const icon = ref('i-lucide-target')
const target = ref(0)
const deadline = ref('')

const depositFor = ref<string | null>(null)
const depositAmount = ref(0)
const depositWallet = ref('')

const walletItems = computed(() =>
  state.value.wallets.map(w => ({ label: w.name, value: w.id, icon: w.icon }))
)

function submitGoal() {
  const t = Number(target.value)
  if (!name.value.trim() || !t || t <= 0) return
  addGoal({
    name: name.value.trim(),
    icon: icon.value || 'i-lucide-target',
    target: t,
    saved: 0,
    deadline: deadline.value || undefined
  })
  name.value = ''
  icon.value = 'i-lucide-target'
  target.value = 0
  deadline.value = ''
  showForm.value = false
}

function submitDeposit(id: string) {
  const amount = Number(depositAmount.value)
  if (amount > 0 && depositWallet.value) depositGoal(id, amount, depositWallet.value)
  depositFor.value = null
  depositAmount.value = 0
  depositWallet.value = ''
}

const iconOptions = [
  'i-lucide-shield-check',
  'i-lucide-plane',
  'i-lucide-laptop',
  'i-lucide-home',
  'i-lucide-car',
  'i-lucide-graduation-cap',
  'i-lucide-ring',
  'i-lucide-heart'
]
</script>

<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <div>
        <h1 class="font-display text-2xl tracking-tight">Tujuan tabungan</h1>
        <p class="text-sm text-muted">Menabung untuk hal yang penting.</p>
      </div>
      <UButton label="Tujuan baru" icon="i-lucide-plus" @click="showForm = !showForm" />
    </div>

    <!-- Add form -->
    <div v-if="showForm" class="card p-5 mb-6">
      <div class="grid sm:grid-cols-2 gap-4">
        <UFormField label="Nama tujuan">
          <UInput v-model="name" placeholder="mis. Dana darurat" />
        </UFormField>
        <UFormField label="Target (Rp)">
          <UInputNumber v-model="target" :min="0" :step="500_000" />
        </UFormField>
        <UFormField label="Ikon">
          <div class="flex flex-wrap gap-1.5">
            <button
              v-for="ic in iconOptions"
              :key="ic"
              type="button"
              class="flex size-9 items-center justify-center rounded-lg text-muted transition-colors"
              :class="icon === ic ? 'bg-primary/15 text-primary ring-2 ring-primary/50' : 'hover:bg-elevated'"
              @click="icon = ic"
            >
              <UIcon :name="ic" class="size-4.5" />
            </button>
          </div>
        </UFormField>
        <UFormField label="Tenggat (opsional)">
          <UInput v-model="deadline" type="date" />
        </UFormField>
      </div>
      <div class="flex justify-end gap-2 mt-4">
        <UButton color="neutral" variant="ghost" label="Batal" @click="showForm = false" />
        <UButton label="Simpan tujuan" @click="submitGoal" />
      </div>
    </div>

    <!-- Goal cards -->
    <div class="grid sm:grid-cols-2 gap-4">
      <div
        v-for="g in state.goals"
        :key="g.id"
        class="card card-hover"
      >
        <div class="p-5">
          <div class="flex items-start justify-between mb-4">
            <div class="flex items-center gap-3">
              <IconChip
                :icon="g.icon"
                color="#12715a"
                box="size-10"
                icon-size="size-5"
              />
              <div>
                <p class="font-medium">{{ g.name }}</p>
                <p v-if="g.deadline" class="text-xs text-muted">
                  tenggat {{ formatDate(g.deadline) }}
                </p>
              </div>
            </div>
            <UDropdownMenu :items="[
              { label: 'Tambah dana', icon: 'i-lucide-plus', onSelect: () => { depositFor = g.id; depositAmount = 0; depositWallet = state.wallets[0]?.id ?? '' } },
              { label: 'Hapus', icon: 'i-lucide-trash-2', color: 'error', onSelect: () => deleteGoal(g.id) }
            ]">
              <UButton icon="i-lucide-ellipsis-vertical" color="neutral" variant="ghost" aria-label="Menu tujuan" />
            </UDropdownMenu>
          </div>

          <UProgress :model-value="Math.round((g.saved / g.target) * 100)" size="sm" />
          <div class="money flex justify-between text-xs text-muted mt-2">
            <span>{{ money(g.saved) }}</span>
            <span>{{ money(g.target) }}</span>
          </div>

          <div v-if="depositFor === g.id" class="flex flex-col gap-2 mt-3">
            <div class="flex gap-2">
              <UInputNumber v-model="depositAmount" :min="0" :step="100_000" class="flex-1" placeholder="Nominal" />
              <UButton label="Tambah" @click="submitDeposit(g.id)" />
            </div>
            <USelect v-model="depositWallet" :items="walletItems" class="w-full" placeholder="Dompet" />
          </div>
        </div>
      </div>
    </div>

    <p v-if="!state.goals.length" class="text-center text-sm text-muted py-10">
      Belum ada tujuan. Buat satu dan mulai menabung.
    </p>
  </div>
</template>
