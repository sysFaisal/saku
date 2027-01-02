export interface Category {
  id: string
  name: string
  icon: string
  color: string
  type: 'expense' | 'income'
}

export interface Wallet {
  id: string
  name: string
  icon: string
  initial: number
}

export interface Transaction {
  id: string
  type: 'expense' | 'income'
  amount: number
  categoryId: string
  walletId: string
  date: string
  note?: string
}

export interface Budget {
  id: string
  categoryId: string
  limit: number
}

export interface Goal {
  id: string
  name: string
  icon: string
  target: number
  saved: number
  deadline?: string
}

export interface FinanceState {
  categories: Category[]
  wallets: Wallet[]
  transactions: Transaction[]
  budgets: Budget[]
  goals: Goal[]
  privateMode: boolean
}

const STORAGE_KEY = 'saku-finance-state-v3'

function defaultState(): FinanceState {
  return {
    privateMode: false,
    categories: [
      { id: 'cat-food', name: 'Makanan & Minuman', icon: 'i-lucide-utensils', color: '#c0703a', type: 'expense' },
      { id: 'cat-transport', name: 'Transportasi', icon: 'i-lucide-bus', color: '#3f7d9c', type: 'expense' },
      { id: 'cat-bills', name: 'Tagihan', icon: 'i-lucide-receipt', color: '#7a5ba6', type: 'expense' },
      { id: 'cat-shopping', name: 'Belanja', icon: 'i-lucide-shopping-bag', color: '#b44a6b', type: 'expense' },
      { id: 'cat-health', name: 'Kesehatan', icon: 'i-lucide-heart-pulse', color: '#2f8f6b', type: 'expense' },
      { id: 'cat-fun', name: 'Hiburan', icon: 'i-lucide-clapperboard', color: '#b23b48', type: 'expense' },
      { id: 'cat-savings', name: 'Tabungan', icon: 'i-lucide-piggy-bank', color: '#12715a', type: 'expense' },
      { id: 'cat-salary', name: 'Gaji', icon: 'i-lucide-briefcase', color: '#12715a', type: 'income' },
      { id: 'cat-freelance', name: 'Freelance', icon: 'i-lucide-laptop', color: '#3f7d9c', type: 'income' },
      { id: 'cat-other-income', name: 'Pemasukan Lain', icon: 'i-lucide-gift', color: '#b9762a', type: 'income' }
    ],
    wallets: [
      { id: 'w-cash', name: 'Uang Tunai', icon: 'i-lucide-banknote', initial: 0 },
      { id: 'w-bank', name: 'Bank', icon: 'i-lucide-landmark', initial: 0 },
      { id: 'w-ewallet', name: 'E-Wallet', icon: 'i-lucide-smartphone', initial: 0 }
    ],
    transactions: [],
    budgets: [],
    goals: []
  }
}

let storageInitialized = false

export function useFinance() {
  const state = useState<FinanceState>('finance', defaultState)

  if (import.meta.client && !storageInitialized) {
    storageInitialized = true
    onMounted(() => {
      const raw = localStorage.getItem(STORAGE_KEY)
      if (raw) {
        try {
          const saved = JSON.parse(raw)
          const merged: FinanceState = { ...defaultState(), ...saved, privateMode: !!saved.privateMode }
          if (!merged.categories.some(c => c.id === 'cat-savings')) {
            const savings = defaultState().categories.find(c => c.id === 'cat-savings')!
            merged.categories = [...merged.categories, savings]
          }
          state.value = merged
        } catch {
          state.value = defaultState()
        }
      }
      watch(state, (value) => {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(value))
      }, { deep: true })
    })
  }

  const uid = () => (import.meta.client ? crypto.randomUUID() : `id-${Date.now()}`)

  // ---- lookups
  const categoryById = (id: string) => state.value.categories.find(c => c.id === id)
  const walletById = (id: string) => state.value.wallets.find(w => w.id === id)

  /** Format Rupiah; disembunyikan menjadi •••• saat mode privat. */
  function money(n: number): string {
    return state.value.privateMode ? '••••' : formatIDR(n)
  }
  function togglePrivate() {
    state.value.privateMode = !state.value.privateMode
  }

  // ---- transactions
  function addTransaction(t: Omit<Transaction, 'id'>) {
    state.value.transactions.unshift({ ...t, id: uid() })
  }
  function updateTransaction(id: string, patch: Partial<Transaction>) {
    const i = state.value.transactions.findIndex(t => t.id === id)
    if (i !== -1) state.value.transactions[i] = { ...state.value.transactions[i], ...patch, id } as Transaction
  }
  function deleteTransaction(id: string) {
    state.value.transactions = state.value.transactions.filter(t => t.id !== id)
  }

  // ---- budgets
  function setBudget(categoryId: string, limit: number) {
    const existing = state.value.budgets.find(b => b.categoryId === categoryId)
    if (limit <= 0) {
      state.value.budgets = state.value.budgets.filter(b => b.categoryId !== categoryId)
      return
    }
    if (existing) existing.limit = limit
    else state.value.budgets.push({ id: uid(), categoryId, limit })
  }

  // ---- goals
  function addGoal(g: Omit<Goal, 'id'>) {
    state.value.goals.push({ ...g, id: uid() })
  }
  function depositGoal(id: string, amount: number, walletId?: string) {
    const goal = state.value.goals.find(g => g.id === id)
    if (!goal) return
    const remaining = Math.max(0, goal.target - goal.saved)
    const actual = Math.min(remaining, amount)
    if (actual <= 0) return
    goal.saved += actual
    if (walletId) {
      addTransaction({
        type: 'expense',
        amount: actual,
        categoryId: 'cat-savings',
        walletId,
        date: todayISO(),
        note: `Menabung: ${goal.name}`
      })
    }
  }
  function deleteGoal(id: string) {
    state.value.goals = state.value.goals.filter(g => g.id !== id)
  }

  function resetState() {
    state.value = defaultState()
  }

  return {
    state,
    categoryById,
    walletById,
    money,
    togglePrivate,
    addTransaction,
    updateTransaction,
    deleteTransaction,
    setBudget,
    addGoal,
    depositGoal,
    deleteGoal,
    resetState
  }
}
