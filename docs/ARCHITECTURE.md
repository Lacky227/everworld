# Architecture
One Loom project separates main and client source sets. Everworld registers items, commands, networking and the server tick. Community handles villager observations and data reloads. Journal is the only client entrypoint. There are no Mixins.

WorldData wraps a per-overworld Simulation. The server thread owns changes. Calendar, Bakery, Rules and Simulation use Java types so the Lab runs the same rules. Snapshot rendering uses Report. Test-only mods live in src/gametest and are excluded from the distributable.

Current limitations include mutable package-level model fields and a single fixed daily pipeline. Extract command handlers and add typed IDs before introducing other types of property or labor.

## Alpha 2 adapters
Active owns a transient per-world registry in WorldData. Resident subclasses Villager and PackAnimal subclasses Llama. Vanilla entity types supply client models and navigation. WALK_TARGET directs residents. The simulator owns identities, household membership, shipments, payroll, skill and health. The bodies opt out of entity serialization. Managed villagers cannot breed, take dropped goods, change dimensions through portals or trade via vanilla offers. Existing vanilla villagers retain vanilla behavior.

Construction validates a founder command and enforces block and entity checks. Worksite, Expedition, Climate and Credit contain Java rules. Atmosphere samples the immediate loaded environment. Gameplay changes run synchronously on the server thread. No new dependency or Mixin is required.

## Municipal development
Active surveys loaded terrain and chooses a site. District owns the regional work queue, inputs, labor allocation, housing and production. Construction verifies terrain and places blocks for both owner and municipal projects. The simulator owns both progress counters. Estate checks deeds. Council links settlements by stable list index. Justice derives reports from live witnesses. DistrictView projects scoped data through Report. No chunk tickets or additional persistent entity stores are used.

## Scheduling
TickBudget selects balanced or pressure limits from the last server tick and mod callback. WorldData owns transient deadlines' inputs and the periodic player ID queue. Active holds transient town visits, crew progress and route cursor. Simulation owns the round-robin regional cursor and per-town watermarks. SavePages is a bounded writer for the same JSON payload. The optional test observer is unset in production. TickProbe and SaveLab ship only in test source sets. Server startup calls the vanilla villager goal factories before players arrive. The results are discarded so vanilla still creates a fresh brain for each entity.
