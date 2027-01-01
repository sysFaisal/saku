<script setup lang="ts">
const navItems = [
  { label: 'Ringkasan', icon: 'i-lucide-layout-dashboard', to: '/' },
  { label: 'Transaksi', icon: 'i-lucide-arrow-left-right', to: '/transactions' },
  { label: 'Anggaran', icon: 'i-lucide-target', to: '/budgets' },
  { label: 'Tujuan', icon: 'i-lucide-piggy-bank', to: '/goals' },
  { label: 'Laporan', icon: 'i-lucide-chart-pie', to: '/reports' }
]

const route = useRoute()
const { state, togglePrivate } = useFinance()
const isTransactions = computed(() => route.path === '/transactions')

useHead({
  title: 'Saku — Kelola uang dengan tenang',
  meta: [
    { name: 'description', content: 'Catat pengeluaran, atur anggaran, dan capai tujuan tabungan dalam satu aplikasi yang tenang.' }
  ]
})
</script>

<template>
  <UApp>
    <div class="min-h-screen bg-default text-default">
      <!-- Sidebar (desktop) -->
      <aside class="hidden lg:flex fixed inset-y-0 left-0 w-64 flex-col border-r border-default bg-elevated/40 px-4 py-6">
        <NuxtLink to="/" class="flex items-center gap-2.5 px-2 mb-8">
          <span class="flex size-9 items-center justify-center rounded-xl bg-primary text-inverted shadow-sm">
            <UIcon name="i-lucide-wallet" class="size-5" />
          </span>
          <span class="font-display text-xl tracking-tight text-default">Saku</span>
        </NuxtLink>

        <nav class="flex flex-col gap-1" aria-label="Navigasi utama">
          <NuxtLink
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="group relative flex items-center gap-2.5 rounded-lg px-3 py-2.5 text-sm font-medium transition-colors"
            :class="route.path === item.to ? 'bg-elevated text-primary shadow-sm' : 'text-muted hover:text-default hover:bg-muted/50'"
          >
            <span
              v-if="route.path === item.to"
              class="absolute left-0 top-1/2 h-5 w-1 -translate-y-1/2 rounded-full bg-primary"
            />
            <UIcon :name="item.icon" class="size-4.5 shrink-0" />
            <span class="truncate">{{ item.label }}</span>
          </NuxtLink>
        </nav>

        <div class="mt-auto flex flex-col gap-3">
          <div class="card p-3.5">
            <div class="flex items-center justify-between gap-2">
              <div class="flex items-center gap-2.5 min-w-0">
                <UIcon :name="state.privateMode ? 'i-lucide-eye-off' : 'i-lucide-eye'" class="size-4 shrink-0 text-muted" />
                <div class="min-w-0">
                  <p class="text-sm font-medium">Sembunyikan saldo</p>
                  <p class="text-xs text-muted truncate">
                    {{ state.privateMode ? 'Angka disembunyikan' : 'Angka tampil normal' }}
                  </p>
                </div>
              </div>
              <USwitch
                :model-value="state.privateMode"
                color="primary"
                @update:model-value="togglePrivate"
              />
            </div>
          </div>
          <div class="flex items-center justify-between px-2">
            <p class="text-[11px] text-dimmed">Saku — uangmu, tenangan</p>
            <UColorModeButton />
          </div>
        </div>
      </aside>

      <!-- Main -->
      <div class="lg:pl-64">
        <!-- Top bar (mobile) -->
        <header class="lg:hidden sticky top-0 z-40 flex items-center justify-between border-b border-default bg-default/90 backdrop-blur px-4 py-3">
          <NuxtLink to="/" class="flex items-center gap-2">
            <span class="flex size-8 items-center justify-center rounded-lg bg-primary text-inverted">
              <UIcon name="i-lucide-wallet" class="size-4" />
            </span>
            <span class="font-display text-lg tracking-tight">Saku</span>
          </NuxtLink>
          <USwitch
            :model-value="state.privateMode"
            color="primary"
            aria-label="Sembunyikan saldo"
            @update:model-value="togglePrivate"
          />
        </header>

        <main class="mx-auto max-w-5xl px-4 py-6 lg:px-10 lg:py-10">
          <NuxtPage />
        </main>
      </div>

      <!-- Bottom nav (mobile) -->
      <nav class="lg:hidden fixed inset-x-0 bottom-0 z-40 border-t border-default bg-elevated/95 backdrop-blur">
        <div class="grid grid-cols-5">
          <NuxtLink
            v-for="item in navItems"
            :key="item.to"
            :to="item.to"
            class="flex flex-col items-center gap-1 py-2.5 text-muted transition-colors hover:text-default"
            :class="[route.path === item.to ? 'text-primary' : '']"
          >
            <UIcon :name="item.icon" class="size-5" />
            <span class="text-[10px] font-medium">{{ item.label }}</span>
          </NuxtLink>
        </div>
      </nav>

      <!-- Floating add button -->
      <UButton
        to="/transactions"
        :class="isTransactions ? 'opacity-0 pointer-events-none' : ''"
        class="fixed bottom-20 lg:bottom-8 right-4 lg:right-8 z-40 rounded-full shadow-lg"
        icon="i-lucide-plus"
        size="xl"
        aria-label="Tambah transaksi"
      />
      <div class="h-16 lg:hidden" />
    </div>
  </UApp>
</template>
