# Architecture
One Loom project separates main and client source sets. Everworld registers items, commands, networking and the server tick. Community handles villager observations and data reloads. Journal is the only client entrypoint. There are no Mixins.

WorldData wraps a per-overworld Simulation. The server thread owns changes. Calendar, Bakery, Rules and Simulation use Java types so the Lab runs the same rules. Snapshot rendering uses Report. Test-only mods live in src/gametest and are excluded from the distributable.

Current limitations include mutable package-level model fields and a single fixed daily pipeline. Extract command handlers and add typed IDs before introducing other types of property or labor.
