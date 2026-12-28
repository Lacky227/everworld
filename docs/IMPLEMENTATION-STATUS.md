Initial inspection found a README only. Milestone 1 in progress. See GAME-DESIGN for acceptance criteria and ROADMAP for execution order. Gate each increment on domain tests, compilation and integration checks where available.
Wrapper generated with Gradle 9.7.1 and Loom 1.18.4. Domain simulation, calendar and native codec written. Integration tests pending.
Server GameTest passed the NBT round trip. Journal and HUD compile. First lab exposed seed correlation and no trade. Revised seed mixing and regional yields produced shipments. Adding integration coverage for inventory and villagers.
Gameplay server run passed all four reported tests, including inventory and resident checks. Added disk reopen coverage for multi-page saves. Testing the wrapper from clean output next.

## Historical alpha 1 checkpoint
Alpha 0.1.0-alpha.1 builds. Only milestone 1 is complete. The remaining milestones have partial coverage or are open. See FINAL-REPORT for exact limitations. The order system added a second Journal page, escrow and schema 2 with a schema 1 upgrade.

Final clean wrapper build and Lab passed in 34 s. Six JUnit tests passed. The GameTest server counted five passing tests including four project methods. Native storage was reopened with 40 towns. The final Lab completed 1,200 days in 345.16 ms with zero ledger drift. JAR integrity, both entrypoints and 59 matching locale keys and placeholder counts checked. SHA-256 5a8992ef06efd2a336e826323ca80b286c2705e3d75765d527bb6cfc37f70ec5.

## Priorities recorded before alpha 2
1. Use JDK 25. In this session run `rtk env JAVA_HOME=/tmp/ew25 ./gradlew --max-workers=4 clean build lab`. The temporary JDK can disappear. Elsewhere set JAVA_HOME to a local JDK 25. Read TESTING for the graphical and multiplayer checks. Run them on a host with a display. Profile the observed 51-tick GameTest delay independently of the Lab.
2. Start with WorldData, Simulation and Community. Add tested fail-closed handling of malformed native saves and recovery for interrupted trades. Add disconnect, permission and replay tests before expanding finance.
3. Link regional citizen IDs to vanilla villager representations with unload, death and conversion tests. Establish loaded eligibility and a protected-site policy before implementing any block placement. Add migration and individual labor assignments, then implement the construction lifecycle in GAME-DESIGN section 10 with obstruction and cancellation GameTests.
4. Continue ROADMAP in order, including all partial systems. Repeat tests after each change. Record actual GUI and Next Vanilla results before release. No pack manifest, graphical client or normal multiplayer verification was available for this checkpoint.

## Alpha 2 development
Rechecked the baseline build, GameTest and Lab. Gradle reused JUnit outputs. The first priority is reconciling typed regional identities with vanilla villagers and testing safe building sites. Schema 3 adds household, worker and location data.

Physical resident projections, daily work, active courier movement and protected workshop logic compile. Added identity, production, ownership, inheritance and obstruction tests. Runtime validation in progress.
Seven reported server tests passed with temporary villager projections, body transitions and chest protection. The client opened the Journal and town view at 854×480 and 960×720 using temporary Xvfb. The separate dedicated launch halted at its EULA prompt. No agreement was made. Lab seed 42 completed 4,800 days with 206 migrants and zero copper drift. See IMPLEMENTATION-MATRIX.md for scope. Added builder wage escrow and an integrated construction check. Verification pending.

## Current checkpoint — 0.1.0-alpha.2
The definition of done is open. See [matrix](IMPLEMENTATION-MATRIX.md), [report](FINAL-REPORT.md), [scenarios](TESTING.md) and [performance](PERFORMANCE.md).

A clean Java 25 build passed in 33 s. All 14 JUnit cases and nine server runner tests passed, eight of which are Everworld methods. The integrated client run passed in 72 s. The separate dedicated server stopped at its EULA requirement. The temporary Xvfb executable is under /tmp/ewdisplay/usr/bin on this host. No user's instance or saves were used. Two Lab scenarios covered 4,800 and 40,000 days. Both conserved copper. Graphify refreshed the local Java graph. It warned that build.gradle could only be partially extracted. Gradle itself compiled successfully.

The final JAR is build/libs/everworld-0.1.0-alpha.2.jar with SHA-256 a1b1150312c0b369928b007a3facdca4fd8c5fd26426e37d1191d97df689cd3e. The final client screenshots are in build/run/clientGameTest/screenshots. Clean builds remove build outputs.

### Exact continuation
1. Read the matrix and inspect Active, Resident, Construction, Expedition, Credit and WorldData. Rebuild with `rtk env JAVA_HOME=/tmp/ew25 ./gradlew --offline --max-workers=4 clean build lab --args="42 4800"` if this host still has the cached JDK and dependencies. Otherwise use JDK 25 and omit --offline. Run `rtk env JAVA_HOME=/tmp/ew25 ./gradlew runClientGameTest` on an isolated graphical display with client assets available.
2. Test actual chunk unload, restart during a project, courier death during day rollover and two-player command races. Extend the nearby workshop integrity inspection to block-break notifications in other loaded areas. Preserve progress when native chunk and ledger saves differ. Add active timing to status and instrument loaded chunk access.
3. Extend site ownership to approved plots and third-party claims before adding more construction templates. Connect native workplaces, household formation, multi-worker recipes and progression. Expand the existing expedition model to new surveyed wilderness sites and physical route obstacles. Avoid creating a second inventory or ledger for entities.
4. Complete remaining systems in ROADMAP order. Retain the comparison against GAME-DESIGN. Run a dedicated test with an authorized EULA setup, then optional pack QA in a disposable copy. No Git mutations.
