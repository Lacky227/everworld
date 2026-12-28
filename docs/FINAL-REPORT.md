# Everworld alpha verification report

**Incomplete.** The [approved scope](GAME-DESIGN.md) remains the acceptance standard. This build is intended for isolated evaluation.

## Distribution
The single mod artifact is `/home/arthur/workspace/everworld/build/libs/everworld-0.1.0-alpha.1.jar`. Install on client and server with Java 25, Minecraft 26.1.2, Fabric Loader 0.20.1 and Fabric API 0.155.5+26.1.2. See [build instructions](../README.md) and [manual scenarios](TESTING.md).

## Evidence
The final clean build passed in 34 seconds. Six JUnit tests passed with zero skips. The runner reported five passing GameTests, including four Everworld methods. Fresh test startup also warned about missing eula.txt and a 51-tick delay during fixtures. The wrapper built common and client sources. JUnit covers calendar boundaries, climate, finite balances and stock, shipments, order escrow and invalid rules. Fabric's server runner exercises native NBT, disk reopen, villager contact persistence and a mock player's wheat sales, bakery payroll and coat. See [performance](PERFORMANCE.md) for the 100-town lab and its limitations.

## Implemented with incomplete verification
The native HUD, Journal, key mapping, two locales, three themes, displayed reports, coins, operator commands, reloading, player founding and multiplayer requests need real client acceptance. No graphical display or Xvfb was available. No normal dedicated process with two connected clients was tested. Disk reopen tested native storage independently of a full world restart. The development runner warns about an absent empty client resource directory. Fresh test worlds log missing server.properties before generating it. Gradle reports deprecated features.

## Partial gameplay
Registered towns, elections, trade, births, mortality, festivals and housing are abstract. Villager contacts have separate identities. Markets cover entire cells. Clothing uses one persisted wool slot. Climate affects comfort and seasonal supply. There is one production chain, one player business type and one contract type. Native saves cannot guarantee crash atomicity across independent inventory and ledger writes.

## Missing release requirements
Physical settlements and citizen reconciliation, families and inheritance, full employment and enterprises, property, construction, roads, moving caravans, companions, kingdoms, diplomacy, military and justice remain open. So do deeper survival and seasons, player careers and Dynasty mode, advanced finance, remaining management screens, content schemas, performance profiles, diagnostic export and optional integrations. The full gap list follows sections 5–28 of the specification. [Compatibility](COMPATIBILITY.md) records the untested pack targets.

No owner decision is required for the next engineering work. [Continuation](IMPLEMENTATION-STATUS.md) lists the recommended sequence.
