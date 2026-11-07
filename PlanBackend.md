

Base /api/v1


/auth/register      — POST { username, email, password }
/auth/login         — POST 
/auth/refresh       — POST
/auth/logout        — POST 


Wallet & Bulanan
/wallet                     — GET → data wallet user
/wallet/monthly?year=2026   — GET → list monthly_wallet yang ada di tahun itu
/wallet/monthly/yy=?mm?     — GET → get-or-create bulan (return monthly_wallet_id, balance, dll)

Sumber Bulanan (dibuat/diambil per monthly_wallet, dipakai saat transaksi)
/monthly-wallets/:monthlyWalletId/income-sources — GET, POST

POST { template_id } → buat/ambil income_source bulan itu (total_income, balance)

/monthly-wallets/:monthlyWalletId/expense-sources — GET, POST

POST { template_id, budget_limit? } → buat/ambil expense_source (budget_limit default dari template jika kosong)



Kategori / Template
/categories/income          — GET, POST { name, icon_id }
/categories/income/:id      — PATCH, DELETE
/categories/expense         — GET, POST { name, icon_id, budget_default }
/categories/expense/:id     — PATCH, DELETE


Transaksi (1 request = buat/hapus transaksi + update agregat saldo)

/transactions?monthlyWalletId=&type=&from=&to=&page=&limit= — GET

/transactions — POST
INCOME: { monthly_wallet_id, type:"INCOME", income_source_id, amount, occurred_at, note? }
EXPENSE: { monthly_wallet_id, type:"EXPENSE", income_source_id, expense_source_id, amount, occurred_at, note? }

(income_source_id = sumber dana; saat EXPENSE dipilih/dikurangi, saat INCOME ditambah)

/transactions/:id — GET (opsional), PATCH, DELETE


Laporan
/reports/monthly?year=?&month=?  — GET
/reports/all?                    — GET

Pendukung
/icons — GET