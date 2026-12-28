# Everworld alpha 3 performance revision

## Matched Lab results

Both runs used the same timed Lab driver, Java 25, 512 MiB heap, one new JVM per seed, 100 towns, 24 surveyed plots each and ten capitalized bakeries. There was no concurrent Minecraft run. The original 27.15 s run overlapped graphical testing and is historical context only. Each paired result below is a single observation, not a confidence interval. Times include daily assertions and reporting. Regional percentiles time only Simulation.process over the towns for one full simulated day.

| Seed | Days | Before | After | Elapsed reduction | Final residents | Project starts |
|---|---:|---:|---:|---:|---:|---:|
| 7331 | 40,000 | 20.607 s | 14.342 s | 30.4% | 6,116 | 1,911 |
| 7 | 4,800 | 2.188 s | 1.434 s | 34.4% | 2,995 | 969 |
| 42 | 4,800 | 2.023 s | 1.406 s | 30.5% | 2,796 | 944 |

| Regional ms | Median | p95 | p99 | Max |
|---|---:|---:|---:|---:|
| 7331 before | 0.465 | 0.761 | 1.207 | 16.619 |
| 7331 after | 0.265 | 0.650 | 1.018 | 9.701 |
| 7 before | 0.353 | 1.141 | 1.352 | 14.770 |
| 7 after | 0.177 | 0.876 | 1.289 | 11.127 |
| 42 before | 0.347 | 0.919 | 1.321 | 14.546 |
| 42 after | 0.186 | 0.781 | 0.992 | 8.843 |

All 423 non-timing output lines matched across the three pairs. Daily copper, grain-equivalent and tracked production material assertions passed. The long run retained 120,100 copper, 226,860 bread, 1,322 functional homes and 34 migration moves. One town was empty. Low wholesale demand and near-cap growth remain unchanged.

## Diagnosis and changes

In a separate baseline Flight Recorder run of seed 7331, the innermost Everworld frame was District.operate in 530 execution samples, Simulation.day in 528 and District.hire in 120. Sampling can attribute inlined work to a caller or a loop backedge. These counts locate hot paths, not precise timing shares. Each vacancy used to count eligible workers and then search from the start. Each home scanned from the start as well. The new daily labor count and forward hiring cursor retain roster order. A matched home prefix skips residents already assigned, with a fallback for roster gaps. The existing aging pass tracks the oldest resident. Random setup is deferred to birth and election days. Unlimited sweeps no longer read the clock per town. Budgeted sweeps retain deadline checks. Expedition still moves the same party and cargo on the original dates.

The per-second active pass previously grouped all towns, spawns, routes and reports in one tick. It now yields between workers, visits and route origins, sharing a deadline with queued player reports. The same crew keeps one placement allowance. Block checks map footprint coordinates directly to a stage, avoiding repeated reconstruction of previous targets while retaining all ground, space, block entity, occupancy and deed checks. The nearby settlement lookup remains a nine-cell search. Active bodies remain capped at 48 and packs at 12. Proximity checks can still scale with connected players.

The balanced profile budgets 3 ms for regional work and 4 ms overall. The pressure profile uses 1 and 2 ms for 20 quiet ticks after a slow frame. Limits are soft. Minimum service, initial roster discovery, a vanilla spawn, a block write, operator single-step, commands or saving can take longer. The 20-slot batch cannot grow indefinitely in normal tick progression. No deadline skips a daily transaction. Sustained input faster than processing capacity can still create regional debt.

## Persistence and overload

The clean-build server stress test restored a 1,024-town world with 12,257 pending town-days after 31 cursor visits. It drained to zero in 102 process calls with a 1 ms budget, taking 103.53 ms cumulatively. A forced rerun alongside a profiled client took 150 calls and 214.02 ms. Both runs drained completely. This synthetic stress runs the calls consecutively inside a fixture. It does not represent 102 measured Minecraft frames. Each town reached day 12 and material and money checks passed.

SaveLab used the same 1,024 initial towns, six warm-up pairs and 20 alternating measured pairs. Original JSON string splitting took 36.336 / 46.287 / 50.203 ms median / p95 / max. The page writer took 32.518 / 44.206 / 45.694 ms and emitted exactly equal strings. The writer avoids an intermediate world-sized string. Encoding is still synchronous and scales with saved state. Loading still joins the pages. Compression, disk I/O and concurrent player saves are outside this measurement. See [reproduction](TESTING.md).

## Integrated server and the 42-tick warning

The original log placed the 2,105 ms warning after a language resource reload, just before disconnect. It lacked a stack trace and per-tick timings. In the matched instrumented baseline a similar 2,046 ms warning occurred around the reload. The largest gap between tick starts in that phase was 3,408.53 ms. The longest measured server tick lasted 10.19 ms and the largest Everworld callback took 0.036 ms. A warning describes accumulated lateness, not necessarily one tick of work.

A separate 2 ms Flight Recorder diagnostic found the server thread parked in Fabric client GameTest's ThreadingImpl.enterPhase via Phaser.arriveAndAwaitAdvance for about 5,663 ms across 62 waits in the six-second window from the resource reload log to player disconnect. The longest single wait was 1,237 ms. A further 409 ms park in Minecraft ChunkMap.saveAllChunks occurred **after** disconnect. This identifies test synchronization as the dominant source of the reproduced reload gap. The original run cannot be conclusively reconstructed. Other overload warnings also occurred during client startup and under diagnostic load. JVM sampling and concurrent build activity affect that diagnostic, which is excluded from the comparison.

A different stall occurred on the first active settlement pass. The baseline active subphase peaked at 170.18 ms. Splitting worker visits alone left a 212.79 ms peak in an intermediate run. A first-visit JFR snapshot found Villager.makeBrain in 25 of 34 sampled stacks containing Active, including vanilla behavior factory initialization. The final version initializes the vanilla adult behavior factories during server startup, without spawning an entity or sharing state between villagers. This shifts some cost into loading. The first startup warm-up cost 98.46 ms. A vanilla entity constructor, block update or class initialization can still exceed a deadline.

### Timing boundaries

Both unprofiled comparisons used Java 25, Minecraft 26.1.2, Fabric Loader 0.20.1, Fabric API 0.155.5+26.1.2, the same two disposable flat worlds and actions through ClientCheck, Xvfb at 1366×900×24, software GL, null audio, offline cached assets and four Gradle workers. The first world covers loaded development, moving 180 blocks, draining 120 accelerated simulation days and returning. The second includes a founder workshop and Ukrainian resource reload. Scheduling and entity paths vary between runs. The graphical scenario checks invariants and progress, not byte-for-byte determinism.

TickProbe times Fabric START_SERVER_TICK through END_SERVER_TICK, including Everworld. Mod time covers the synchronous Everworld tick callback including its direct vanilla calls, active work, report preparation and send. It excludes separate command handlers, native autosave serialization outside that callback and vanilla AI ticks. Level events provide an overlapping proxy for entity and world processing. They cannot separate every chunk task, NPC or mod. Rendering runs on the client. The start interval also captures synchronization, idle time and work outside the tick brackets. Percentiles use nearest rank in milliseconds. The 6-tick reload sample is small. No frame-rate or dedicated-server claim follows from these measurements.

| Phase | Run | Ticks | Server median / p95 / p99 / max | Everworld median / p95 / p99 / max | Mean start interval |
|---|---|---:|---|---|---:|
| loading | Before | 35 | 6.046 / 24.173 / 170.618 / 170.618 | 0.049 / 1.454 / 13.825 / 13.825 | 79.494 |
| loading | After | 42 | 8.195 / 62.546 / 136.469 / 136.469 | 0.065 / 5.010 / 84.622 / 84.622 | 91.482 |
| active | Before | 612 | 2.885 / 7.680 / 20.675 / 178.465 | 0.027 / 0.386 / 2.412 / 170.516 | 50.253 |
| active | After | 612 | 4.147 / 9.935 / 22.220 / 42.331 | 0.035 / 0.421 / 2.571 / 17.823 | 50.371 |
| travel | Before | 60 | 1.395 / 24.473 / 68.832 / 68.832 | 0.023 / 0.059 / 2.851 / 2.851 | 49.800 |
| travel | After | 60 | 2.432 / 16.846 / 46.177 / 46.177 | 0.033 / 0.125 / 4.253 / 4.253 | 50.888 |
| catchup | Before | 150 | 1.173 / 1.887 / 2.466 / 2.706 | 0.124 / 0.358 / 1.330 / 1.400 | 49.981 |
| catchup | After | 150 | 1.935 / 3.376 / 5.201 / 7.759 | 0.144 / 0.469 / 2.145 / 2.884 | 50.555 |
| return | Before | 542 | 2.206 / 4.496 / 12.287 / 54.344 | 0.022 / 0.068 / 1.666 / 9.333 | 50.077 |
| return | After | 542 | 2.865 / 5.712 / 9.507 / 41.144 | 0.025 / 0.365 / 1.903 / 8.745 | 50.304 |
| workshop | Before | 642 | 1.598 / 2.939 / 3.867 / 5.189 | 0.020 / 0.100 / 1.118 / 1.627 | 50.075 |
| workshop | After | 642 | 2.840 / 5.472 / 8.140 / 14.611 | 0.030 / 0.225 / 1.796 / 4.089 | 50.811 |
| reload | Before | 6 | 2.671 / 10.193 / 10.193 / 10.193 | 0.022 / 0.036 / 0.036 / 0.036 | 681.865 |
| reload | After | 6 | 3.285 / 8.381 / 8.381 / 8.381 | 0.026 / 2.039 / 2.039 / 2.039 | 764.126 |

The two first-world play segments together (active and return, 1,154 ticks each run) had the following distributions. This excludes travel, deliberate catch-up, loading and menus.

| Cost in ms | Median | p95 | p99 | Max |
|---|---:|---:|---:|---:|
| Server before | 2.494 | 6.424 | 18.106 | 178.465 |
| Server after | 3.429 | 8.814 | 17.283 | 42.331 |
| Everworld callback before | 0.024 | 0.348 | 2.214 | 170.516 |
| Everworld callback after | 0.030 | 0.377 | 2.392 | 17.823 |
| All level ticks before | 2.139 | 5.468 | 11.901 | 55.283 |
| All level ticks after | 2.952 | 6.931 | 13.221 | 37.449 |

Mean tick-start intervals of 50.170 and 50.340 ms correspond to approximately 19.93 and 19.87 TPS. Median and p95 server time rose along with level processing. The final callback stayed within 3 ms at p99 during play but exceeded 5 ms at the maximum. This is evidence for a smaller worst observed stall and faster headless processing, not an across-the-board server speedup.

Phase boundaries depend on the client finishing chunk download. In the final run the first physical work already began in loading. Across first-world loading **and** active play the worst observed active subphase fell from 170.18 to 53.69 ms, and the worst mod callback fell from 170.52 to 84.62 ms. The latter includes an 82.11 ms report/discovery subphase. Startup still logged a 56-tick warning. The second server in the same JVM warmed the behavior factories in 0.90 ms. These are individual wall-clock observations with class loading, JIT, scheduling and native work included. One-player data cannot establish scalability to many simultaneous clients.

Both runs registered growth from 19 to 20 residents and four project starts. In both, regional debt peaked at 119 after the first scheduled day and ended at zero. Physical work depends on arrival and movement timing. The test checks household use, payroll, goods, cash conservation and reconciliation rather than identical packet or pathfinding traces. No owner EULA decision, standalone deployment, pack changes or existing world access were required.

The final native client task passed in 153 s. A 40-tick warning occurred during the second world and the longest interval in the reload phase was 3,852 ms despite a maximum 8.38 ms measured tick. The dedicated server was not launched. No EULA was accepted.
