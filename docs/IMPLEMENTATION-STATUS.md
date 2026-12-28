Initial inspection found a README only. Milestone 1 in progress. See GAME-DESIGN for acceptance criteria and ROADMAP for execution order. Gate each increment on domain tests, compilation and integration checks where available.
Wrapper generated with Gradle 9.7.1 and Loom 1.18.4. Domain simulation, calendar and native codec written. Integration tests pending.
Server GameTest passed the NBT round trip. Journal and HUD compile. First lab exposed seed correlation and no trade. Revised seed mixing and regional yields produced shipments. Adding integration coverage for inventory and villagers.
Gameplay server run passed all four reported tests, including inventory and resident checks. Added disk reopen coverage for multi-page saves. Testing the wrapper from clean output next.

## Current checkpoint
Alpha 0.1.0-alpha.1 builds. Only milestone 1 is complete. The remaining milestones have partial coverage or are open. See FINAL-REPORT for exact limitations. The order system added a second Journal page, escrow and schema 2 with a schema 1 upgrade.

Final clean wrapper build and Lab passed in 34 s. Six JUnit tests passed. The GameTest server counted five passing tests including four project methods. Native storage was reopened with 40 towns. The final Lab completed 1,200 days in 345.16 ms with zero ledger drift. JAR integrity, both entrypoints and 59 matching locale keys and placeholder counts checked. SHA-256 5a8992ef06efd2a336e826323ca80b286c2705e3d75765d527bb6cfc37f70ec5.

## Continue here
1. Use JDK 25. In this session run `rtk env JAVA_HOME=/tmp/ew25 ./gradlew --max-workers=4 clean build lab`. The temporary JDK can disappear. Elsewhere set JAVA_HOME to a local JDK 25. Read TESTING for the graphical and multiplayer checks. Run them on a host with a display. Profile the observed 51-tick GameTest delay independently of the Lab.
2. Start with WorldData, Simulation and Community. Add tested fail-closed handling of malformed native saves and recovery for interrupted trades. Add disconnect, permission and replay tests before expanding finance.
3. Link regional citizen IDs to vanilla villager representations with unload, death and conversion tests. Establish loaded eligibility and a protected-site policy before implementing any block placement. Add migration and individual labor assignments, then implement the construction lifecycle in GAME-DESIGN section 10 with obstruction and cancellation GameTests.
4. Continue ROADMAP in order, including all partial systems. Repeat tests after each change. Record actual GUI and Next Vanilla results before release. No pack manifest, graphical client or normal multiplayer verification was available for this checkpoint.
