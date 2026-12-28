# Verification
Use Java 25. Run `./gradlew test` for JUnit or `./gradlew runGameTest` for the headless Minecraft test server. `./gradlew clean build lab` rebuilds the artifact, runs both and exercises 100 towns. Test outputs live under build/test-results and build/run/gameTest. The runner includes its own test alongside Everworld's four annotated methods. The inventory fixture uses makeMockServerPlayerInLevel, deprecated for removal in the tested version.

Run `./gradlew lab --args="42 1200"` to choose a seed and number of days. Every day verifies ledger conservation. Output includes cumulative capped trade relations, population, stored bread, issued money and the size of the bounded chronicle. Compare identical inputs excluding elapsed time.

## Manual acceptance still required
1. Start an isolated 26.1.2 instance with the pinned mods. Join a new world. Check normal survival, J, all theme and HUD options, GUI scales and both languages. Verify key rebinding and reconnection.
2. Sell ten wheat, deposit and withdraw ten, withdraw a coin and redeem it. Try empty hands, a full inventory, depleted stock and a second player racing for the last item. The ledger difference should remain zero.
3. Post a wheat order, deliver from a different account, collect once and retry. Repeat with an unfilled order. Pause and step seven times for the refund. Check permissions from a non-operator.
4. Equip armor and the coat. Compare warmth in rain and under a roof. Sleep across a seasonal boundary. Restart the dedicated server and verify the date, people, clothing and balances.
5. Found in wilderness, open a bakery, leave the region and watch dividends. Check the market on return. Test reload with valid and invalid values and compare existing villager names.
6. Repeat in a copy of Next Vanilla, then profile live server ticks, saves and client frames. Do not use a production save for crash testing.
