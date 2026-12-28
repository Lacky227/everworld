# Alpha 2 performance evidence

Linux x86-64, Ryzen 7 4800H, Corretto 25.0.5.1. Each run uses 100 towns and checks the aggregate ledger every day. Times include console reporting and exclude Minecraft startup. Results are single observations without warm-up.

| Seed | Days | Elapsed | Population | Bread | Migrants | Issued copper | Drift |
|---|---:|---:|---:|---:|---:|---:|---:|
| 42 | 4,800 | 1.330 s | 3,992 | 146,860 | 206 | 124,000 | 0 |
| 7331 | 40,000 | 11.600 s | 4,277 | 162,628 | 6,552 | 120,100 | 0 |

The second scenario ran the compiled Lab directly with a 384 MiB heap. Migrants count moves, so one person can contribute more than once. A long run with stable totals does not establish balanced gameplay. The capped trade relationship sum plateaued late in the second run.

The regional clock and sweep use a soft 3 ms target, shortened to 1 ms after a slow sample. Active reconciliation, per-player reports, particle and heat sampling, encoding and operator commands fall outside that timer. The clean server GameTest logged a 46-tick delay, and the workshop repair rerun logged a 40-tick delay while running fixtures that include synchronous disk IO. Client testing under software rendering also showed delays. Sustained 20 TPS, the full 3–5 ms target, shader performance and the maximum population case remain unverified.

Towns cap at 1,024 and 64 residents each. Active uses a 48-resident and 12-llama limit, reads existing loaded surface cells, and issues no chunk tickets. Every second it checks at most 128 registered travel origins and up to nine cell lookups per player for residents. Native mob navigation and nearby block access need live chunk instrumentation. There is no performance profile selector.
