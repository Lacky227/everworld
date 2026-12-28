# Everworld 0.1.0-alpha.2

**Incomplete. Use disposable worlds.** [Requirement matrix](IMPLEMENTATION-MATRIX.md) tracks the original scope. [Continuation](IMPLEMENTATION-STATUS.md) lists the next engineering steps.

## Installation
The artifact is `/home/arthur/workspace/everworld/build/libs/everworld-0.1.0-alpha.2.jar`. Install it alongside Fabric API 0.155.5+26.1.2 in the mods directories on both sides with Minecraft 26.1.2, Fabric Loader 0.20.1 and Java 25. Remove the previous mod JAR from the test instance first. Back up any test save before upgrading. Schema 3 cannot be downgraded.

## Physical gameplay since alpha 1
Named residents use vanilla villager bodies and navigation around settlement anchors. They earn wages for consuming grain to make bread and can build a founder-authorized workshop one block per successful visit. The Journal displays the center, nearby residents, cargo, wetness and building progress. Worksite previews use particles. The finished 18-block shelter includes a usable crafting table. Chest obstruction halts placement. No automatic clearing or demolition occurs.

Other additions include household membership, a parent reference, savings inheritance, courier and pack projections, freight delays, migration and resettlement. Credit is treasury-backed with partial repayment, one extension and a default penalty. Wetness, drying, heating, autumn leaves and winter flurries add atmospheric effects without damage.

## Executed verification
The clean wrapper build passed. Fourteen JUnit tests passed with no skips. The Minecraft server runner reported nine passes including eight project methods. A deliberately invalid ledger logged an error and remained locked with original pages preserved. Tests reopened native storage with 40 towns, recreated a villager after NBT serialization, verified a single wage, checked death and inheritance, blocked a chest collision, retained cargo after pack loss and checked armor with the separate coat. Archive inspection verified both entrypoints, exclusion of tests and 94 matching English and Ukrainian keys and placeholder counts.

The integrated client ran with temporary Xvfb and software rendering. J opened the English Journal at 854×480. Resizing to 960×720 exposed the settlement page. The integrated fixture assigned a founder and supplied logs through server handlers, then villagers finished the project on real ticks. Ukrainian resources and alternate themes were exercised. A boundary issue found during this workflow led to the shared 32-block local lookup. The client logged unavailable narrator support, test-session Realms authentication errors, a filtering option warning and a missing X11 cursor shape. No accessibility or shader certification is implied.

A separate dedicated-server client test stopped at Minecraft's EULA requirement and timed out. No agreement was accepted. The headless GameTest server did start. Ordinary dedicated multiplayer, simultaneous players, full process restart, abrupt shutdown and Next Vanilla compatibility remain unverified.

[Performance](PERFORMANCE.md) records 4,800-day and 40,000-day runs with zero ledger drift and the live-test timing limitations. [Testing](TESTING.md) includes manual acceptance scenarios. [Player guide](USER-GUIDE.md) describes controls.

## Remaining gaps and risks
Physical bodies represent a small subset of each population. Their exact positions, vanilla brain memories and equipment are not serialized. Existing villagers remain distinct. Travel follows estimated positions and cargo remains a single logical shipment. The simulator can settle freight despite physical path obstacles. No full vehicles or autonomous new colonies exist. Workshop construction requires a player-founded site, with no third-party claim integration. No independent plot market, comprehensive families, diverse production chains, organized states, treaties, military, justice, passenger network or Dynasty mode is complete. Climate, finance and management are partial. Native world, chunk and player saves can diverge after interruption. See [persistence](PERSISTENCE.md).

No product decision blocks continued development. Dedicated verification requires an authorized test server setup.

### Final server correction
The client screenshots were captured before the last server-only integrity check. The nearby inspection now suspends the workshop production bonus after dismantling and restores eligibility after manual repair. The server protection GameTest exercised both outcomes. This does not detect remote changes while the site is unloaded.
