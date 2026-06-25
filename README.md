# Batch Processing Engine

Monorepo untuk Sistem Pemrosesan Data Massal.

## Struktur

- `be`: Backend Spring Boot + Spring Batch.
- `fe`: Frontend Next.js.
- `docs/PRD.md`: PRD teknis sebagai sumber scope awal.

## Command Awal

- `npm run test:be`: menjalankan test backend dengan cache Gradle lokal.
- `npm run build:be`: build backend.
- `npm run dev:be`: menjalankan backend Spring Boot.
- `npm run lint:fe`: lint frontend.
- `npm run build:fe`: build frontend.
- `npm run dev:fe`: menjalankan frontend Next.js.

## Catatan Init

Stack ini mengikuti PRD:

- Backend: Spring Boot, Spring Batch, PostgreSQL/JPA, Clean Architecture package boundary.
- Frontend: Next.js, TypeScript, React Query untuk polling status job pada fase implementasi.

Fase saat ini hanya inisialisasi project, belum implementasi fitur batch.
