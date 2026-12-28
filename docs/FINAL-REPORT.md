# Everworld alpha 3 verification

The [approved scope](GAME-DESIGN.md) remains incomplete. The [matrix](IMPLEMENTATION-MATRIX.md) tracks evidence and limitations. See [continuation instructions](IMPLEMENTATION-STATUS.md) and [player controls](USER-GUIDE.md).

## Distribution
`/home/arthur/workspace/everworld/build/libs/everworld-0.1.0-alpha.3.jar` is the only JAR in build/libs. Size 123,289 bytes. SHA-256 `2b4f081c1cd63e57537159a5ac25e4d01bf6d4c1c0f3106b5d6f32ed880e5195`. ZIP integrity, version, both entrypoint classes, exclusion of the Lab and test classes, and 174 matching English and Ukrainian keys with matching %s counts were checked. Install matching builds on client and server with Java 25, Minecraft 26.1.2, Fabric Loader 0.20.1 and Fabric API 0.155.5+26.1.2. The tests run Loom development classes. A packaged modpack launch remains unverified.

## Baseline and regression results
The forced alpha 2 build, 14 unit tests, nine server runner tests and graphical client passed. Its seed 7331 run ended with 4,277 residents, 6,552 migration moves and 120,100 copper after 40,000 days. Alpha 3 passed a clean build and subsequent expanded checks with 22 JUnit tests, ten Everworld server methods plus one runner test, and one graphical client suite. No browser interface is involved.

## Connected gameplay
The first disposable flat world had no owner. Nineteen residents shared capacity for twenty. The planner anticipated the next birth, surveyed a site, committed 12 timber and reserved 18 copper. Nearby villagers built the 18-stage home during daylight. The harness moved the player 180 blocks away, checked that bodies retired, then advanced calendar time by 120 days through a test-only clock change. Normal server scheduling drained the backlog. There were 20 residents, an occupied home, four projects started, 1,224 district operating wages and 1,873 treasury copper. A second project was paid, functional and physically unplaced. After return, the test found active residents and the second project physically complete at 18 paid stages, with balanced district materials and copper. Food was checked after regional growth.

The seed supplied initial housing pressure. No founder, construction command or admin action initiated this scenario. It does not demonstrate a first birth triggering the shortage, routine chunk unload on all terrain, physical trading with another town, or completion of all four structures. Homes use a small open frame and assigned household. Actual vanilla bed use was not demonstrated.

A second world checked J, ledger navigation, plots, council, investment, planning, founder authorization, manual workshop construction, Ukrainian reload and themes. Ownership and logs for that workshop were supplied by the test fixture. An earlier run reached only 17 stages in the allotted time. The final test allowed another 160 ticks and the active roster now favors available adults. Worker pathfinding can still delay completion. Screenshots are under `build/run/clientGameTest/screenshots` from 0000_autonomous-frame through 0012_uk-vanilla. These are generated outputs and can be removed by clean or subsequent runs.

## Other checks
* A server test placed six farm blocks, advanced remote labor and production, reloaded the model and placed the remaining twelve without paying again. The native disk test reopened 40 towns with the wallet, a partially paid municipal project and its worker. Codec checks cover identity, order escrow, rejected pages and simulated legacy saves including omitted schema 3 fields. Production world upgrades and destructive crash recovery remain untested.
* Server fixtures covered chest protection, damaged worksite inspection, named bodies, caravan pack death and delay, inventory operations, clothing, sight-dependent fines and settlement of a fine. Unit scenarios covered winter grain shortage, farm planning, freight and treaty acceptance, migration, partnership dividends, demand gating, political succession, secession, lease expiry, sale and tax. These are separate scenarios.
* [Lab measurements](PERFORMANCE.md) include all three seeds, resource checks, business outcomes and a 42-tick integrated server delay. Production tuning corrected population collapse and speculative overproduction. Trade demand is still weak. No live server performance guarantee is established.
* The local Graphify code graph was refreshed. Its Gradle parser warned about partial extraction. Gradle itself built successfully.

## Blockers
The standalone server previously stopped for the Minecraft EULA. No owner acceptance is present. Next Vanilla was unavailable in inspected locations. No third-party compatibility or Xaero overlay was verified. See [specific owner action and isolated testing](COMPATIBILITY.md).
