# Deploy C2 ke Supabase

Project: `https://aimzejwiiqwhpvhzzxgr.supabase.co`

## 1. Buat tabel

Dashboard → **SQL Editor** → New query → tempel seluruh isi `schema.sql` → **Run**.
Ini membuat tabel `devices`, `commands`, `results`, index, RLS, dan bucket
privat `uploads`.

## 2. Deploy Edge Function

Dashboard → **Edge Functions** → **Create function** / **Deploy**:

- Nama: `api` (harus persis)
- Kode: tempel seluruh isi `api/index.ts`
- **JWT verification: OFF** (matikan "Enforce JWT Verification")
  karena APK memakai header `X-Token` sendiri, bukan JWT Supabase.

Via CLI alternatif:

```bash
supabase functions deploy api --project-ref aimzejwiiqwhpvhzzxgr --no-verify-jwt
```

## 3. Set secrets function

Dashboard → Edge Functions → **api** → Settings/Secrets:

| Secret | Nilai |
|---|---|
| `C2_TOKEN` | sama dengan `SHARED_SECRET` APK — lihat `cat ~/c2.token` di Termux |
| `ADMIN_PASS` | password panel, pilih sendiri |

`SUPABASE_URL` dan `SUPABASE_SERVICE_ROLE_KEY` disediakan otomatis oleh runtime,
tidak perlu diisi.

## 4. Tes

Base URL function:

```
https://aimzejwiiqwhpvhzzxgr.supabase.co/functions/v1/api
```

```bash
curl -H "X-Token: $(cat ~/c2.token)" \
  https://aimzejwiiqwhpvhzzxgr.supabase.co/functions/v1/api/api/cmd/test
# -> []
```

Panel: buka `https://aimzejwiiqwhpvhzzxgr.supabase.co/functions/v1/api/admin`
di browser → login Basic Auth: user `admin`, password `ADMIN_PASS`.

## 5. Arahkan APK ke Supabase

Setelah function jalan, secret `C2_URL` di repo GitHub diisi:

```
https://aimzejwiiqwhpvhzzxgr.supabase.co/functions/v1/api
```

lalu rebuild:

```bash
gh workflow run build.yml -R HiuraKiyowoo/sysupdate
```

Catatan kuota: device poll tiap 20 detik ≈ 130 ribu invocation/bulan per
device. Free tier Edge Functions 500 ribu/bulan, jadi aman untuk beberapa
device. Kalau device banyak, naikkan interval poll di `RatService.kt`.
