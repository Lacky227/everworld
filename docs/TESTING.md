# Verification
Use Java 25. Run `./gradlew test` for JUnit or `./gradlew runGameTest` for the headless Minecraft test server. `./gradlew clean build lab` rebuilds the artifact, runs both and exercises 100 towns. Test outputs live under build/test-results and build/run/gameTest. The runner includes its own test alongside Everworld's ten server methods. The inventory fixture uses makeMockServerPlayerInLevel, deprecated for removal in the tested version.

Run `./gradlew lab --args="42 1200"` to choose a seed and number of days. Every day verifies copper, food in grain equivalents and district material balances. The fixture supplies 24 survey results per town and transfers 20 copper to a delegated bakery in every tenth town. Output includes cumulative capped trade relations, population, stored bread, issued money and the size of the bounded chronicle. Compare identical inputs excluding elapsed time.

## Manual acceptance still required
1. Start an isolated 26.1.2 instance with the pinned mods. Join a new world. Check normal survival, J, all theme and HUD options, GUI scales and both languages. Verify key rebinding and reconnection.
2. Sell ten wheat, deposit and withdraw ten, withdraw a coin and redeem it. Try empty hands, a full inventory, depleted stock and a second player racing for the last item. The ledger difference should remain zero.
3. Post a wheat order, deliver from a different account, collect once and retry. Repeat with an unfilled order. Pause and step seven times for the refund. Check permissions from a non-operator.
4. Equip armor and the coat. Compare warmth in rain and under a roof. Sleep across a seasonal boundary. Restart the dedicated server and verify the date, people, clothing and balances.
5. Found in wilderness, open a bakery, leave the region and watch dividends. Check the market on return. Test reload with valid and invalid values and compare existing villager names.
6. Repeat in a copy of Next Vanilla, then profile live server ticks, saves and client frames. Do not use a production save for crash testing.

## Regression checks
Run `./gradlew clean build lab --args="42 4800"` and `./gradlew lab --args="7331 40000"`. A deliberate bad-ledger test logs an invalid ledger exception. Assert that the returned data is locked and the original pages are unchanged. The storage fixture uses a separate temporary directory under build/run/gameTest. The physical suite checks resident replacement, wages, chest obstruction, workshop completion and pack death. TradeTest equips an iron chestplate before the wool coat.

With a working display run `./gradlew runClientGameTest`. The client suite creates a disposable world, opens the Journal with J, changes size, verifies founder authorization, uses server fixture setup to assign ownership and supply logs, then waits for actual resident ticks. It reloads Ukrainian resources and changes theme. Screenshots appear under build/run/clientGameTest/screenshots. The optional dedicated portion uses EVERWORLD_TEST_DEDICATED=1 and needs a separately authorized EULA setup. The default suite does not start it.

Repeat preview and supply through buttons in survival. Check the 32-block cross-cell radius, blocked placements, logout before completion, cancel, restart and payment totals. Verify all player permissions on two separate clients. Test claims and villager behavior on a disposable pack copy before any real world use.

The first client world exercises automatic construction with no founder. The harness moves the player away and advances the simulation clock by 120 days, letting server ticks process the queue. It checks occupied housing, jobs, wages, abstract construction and the return to physical work. The second world checks the four ledger pages and founder workshop. Allow daylight and pathfinding time. The server suite also checks a partially placed farm across an NBT-backed data model round trip and the sight and payment rules for fines. The farm test uses the JSON pages directly. Disk storage has a separate test.
