<script setup lang="ts">
import type { Transaction } from '~/composables/useFinance'

const props = defineProps<{
  open: boolean
  editing?: Transaction | null
}>()

const emit = defineEmits<{
  (e: 'update:open', value: boolean): void
}>()

const { state, addTransaction, updateTransaction, categoryById } = useFinance()

const type = ref<'expense' | 'income'>('expense')
const amount = ref(0)
const categoryId = ref('')
const walletId = ref('')
const note = ref('')
const date = ref(todayISO())
const error = ref('')

watch(() => props.open, (open) => {
  if (!open) return
  const t = props.editing
  type.value = t?.type ?? 'expense'
  amount.value = t?.amount ?? 0
  categoryId.value = t?.categoryId ?? expenseCategories.value[0]?.id ?? ''
  walletId.value = t?.walletId ?? state.value.wallets[0]?.id ?? ''
  note.value = t?.note ?? ''
  date.value = t?.date ?? todayISO()
  error.value = ''
})

const expenseCategories = computed(() => state.value.categories.filter(c => c.type === 'expense'))
const incomeCategories = computed(() => state.value.categories.filter(c => c.type === 'income'))
const categories = computed(() => (type.value === 'expense' ? expenseCategories.value : incomeCategories.value))

function setType(value: 'expense' | 'income') {
  if (type.value === value) return
  type.value = value
  categoryId.value = categories.value[0]?.id ?? ''
}

const categoryItems = computed(() =>
  categories.value.map(c => ({ label: c.name, value: c.id, icon: c.icon }))
)
const walletItems = computed(() =>
  state.value.wallets.map(w => ({ label: w.name, value: w.id, icon: w.icon }))
)

function submit() {
  const value = Number(amount.value)
  if (!value || value <= 0 || !categoryId.value || !walletId.value) {
    error.value = 'Lengkapi jumlah, kategori, dan dompet.'
    return
  }
  if (!date.value) {
    error.value = 'Tanggal wajib diisi.'
    return
  }
  const payload = {
    type: type.value,
    amount: value,
    categoryId: categoryId.value,
    walletId: walletId.value,
    date: date.value,
    note: note.value || undefined
  }
  if (props.editing) updateTransaction(props.editing.id, payload)
  else addTransaction(payload)
  emit('update:open', false)
}
</script>

<template>
  <UModal
    :open="open"
    :title="editing ? 'Ubah transaksi' : 'Tambah transaksi'"
    @update:open="emit('update:open', $event)"
  >
    <template #content>
      <UForm class="p-6 sm:p-8 flex flex-col gap-5">
        <!-- Type toggle -->
        <div class="grid grid-cols-2 gap-2 rounded-xl bg-elevated p-1">
          <button
            v-for="t in (['expense', 'income'] as const)"
            :key="t"
            type="button"
            class="rounded-lg py-2 text-sm font-medium transition-colors"
            :class="type === t ? 'bg-primary text-inverted' : 'text-muted hover:text-default'"
            @click="setType(t)"
          >
            {{ t === 'expense' ? 'Pengeluaran' : 'Pemasukan' }}
          </button>
        </div>

        <UFormField label="Jumlah">
          <UInputNumber
            v-model="amount"
            :min="0"
            :step="1000"
            placeholder="0"
            size="xl"
            autofocus
            class="w-full"
          />
        </UFormField>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <UFormField label="Kategori">
            <USelect v-model="categoryId" :items="categoryItems" class="w-full" />
          </UFormField>
          <UFormField label="Dompet">
            <USelect v-model="walletId" :items="walletItems" class="w-full" />
          </UFormField>
        </div>

        <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <UFormField label="Tanggal">
            <UInput v-model="date" type="date" class="w-full" />
          </UFormField>
          <UFormField label="Catatan">
            <UInput v-model="note" placeholder="opsional" class="w-full" />
          </UFormField>
        </div>

        <p v-if="error" class="text-sm text-error">{{ error }}</p>

        <div class="flex justify-end gap-2 mt-2">
          <UButton color="neutral" variant="ghost" label="Batal" @click="emit('update:open', false)" />
          <UButton :label="editing ? 'Simpan' : 'Catat'" icon="i-lucide-check" @click="submit" />
        </div>
      </UForm>
    </template>
  </UModal>
</template>
