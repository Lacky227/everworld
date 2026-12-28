# EVERWORLD — MASTER IMPLEMENTATION TASK

## 1. Mission

You are acting as the principal Minecraft mod engineer, software architect, gameplay systems designer, integration engineer, and QA engineer responsible for implementing Everworld.

Build a complete, playable, integrated Minecraft mod from the current repository.

**Project:** Everworld  
**Mod ID:** everworld  
**Tagline:** The world lives beyond you.  
**Target Minecraft:** 26.1.2  
**Mod loader:** Fabric  
**Language:** Java  
**Distribution:** One mod, one Gradle project, one JAR.

Everworld transforms Minecraft into a living, persistent civilization simulation while preserving the freedom, appearance, atmosphere, and fundamental gameplay of vanilla Minecraft.

The world must exist and develop independently of the player.

The player may remain an ordinary Minecraft adventurer, become a worker, merchant, entrepreneur, landowner, political leader, military commander, or founder of a civilization.

None of these activities are mandatory.

This is a comprehensive implementation assignment, not a request for a prototype, architecture demonstration, collection of placeholders, or isolated proof of concept.

## 2. Execution protocol

Work autonomously within the approved scope.

Before implementing:

- Inspect the repository and development environment.
- Read all existing repository instructions.
- Verify the actual Minecraft 26.1.2 development requirements.
- Verify compatible Java, Gradle, Fabric Loader, Fabric API, Loom, mappings, and testing APIs.
- Use authoritative documentation and actual dependency metadata.
- Do not assume APIs from older Minecraft versions still exist.
- Establish a reproducible build.
- Create the project specification and implementation plan inside the repository.

Organize implementation into internal milestones, but treat them as parts of this single assignment.

Do not stop after producing a plan or implementing the foundation.

Continue through the approved systems, integration, testing, optimization, and release preparation as far as the execution environment permits.

Maintain a persistent implementation status document containing completed functionality, remaining work, verification results, blockers, and exact continuation instructions.

Never report unfinished functionality as complete.

Do not perform Git mutations. The owner manages branches, commits, merges, tags, and pushes.

## 3. Product principles

The following principles are mandatory:

- Vanilla-first gameplay.
- Vanilla-compatible visual identity.
- Organic world development.
- Persistent NPC identities.
- Meaningful economic activity.
- Player freedom.
- Optional participation in civilization systems.
- Server-authoritative gameplay.
- Performance-aware simulation.
- Singleplayer and multiplayer support.
- Data-driven content.
- No mandatory external services.
- No mandatory LLM integration.
- No external database.
- No forced chunk loading for background simulation.
- No separate Everworld addons.
- No mandatory storyline, character class, or starting scenario.
- No destructive modifications to protected player structures.
- No fabricated implementation or test results.

Preserve ordinary Minecraft crafting, mining, exploration, combat, enchanting, redstone, farming, dimensions, and survival progression.

Everworld must complement Minecraft rather than replace it.

## 4. Technical architecture

Use a modular monolith with pragmatic Domain-Driven Design and Ports & Adapters where they provide clear value.

Use one Gradle project and produce one distributable mod JAR.

Suggested internal package structure:

```text
dev.everworld
├── bootstrap
├── core
├── simulation
├── population
├── civilization
├── settlement
├── territory
├── construction
├── economy
├── production
├── politics
├── diplomacy
├── military
├── transport
├── climate
├── survival
├── social
├── player
├── chronicles
├── persistence
├── networking
├── integration
├── compatibility
├── observability
└── config
```

Separate client-only code from common and dedicated-server code.

Keep simulation rules independent of Minecraft implementation details wherever practical.

Use typed identifiers, domain commands, queries, and events.

Avoid unnecessary abstraction, excessive boilerplate, global mutable singletons, uncontrolled cross-module dependencies, and speculative infrastructure.

Use native Fabric APIs first.

Use Mixin only when necessary. Document every Mixin and its compatibility implications.

Do not introduce Spring, Hibernate, external databases, external servers, or unrelated application frameworks.

## 5. Simulation engine

Implement a centralized simulation engine with:

- Simulation clock.
- System registration.
- Scheduling.
- Execution priorities.
- Adaptive tick budgets.
- Spatial indexing.
- Deterministic random generation where appropriate.
- Bounded task queues.
- Typed commands and events.
- Simulation diagnostics.
- Physical and abstract state reconciliation.

Implement three simulation levels:

### Active

Physical Minecraft entities and blocks in loaded, eligible chunks.

Support real movement, interactions, work, construction, transport, combat, and other observable activities.

### Regional

Simplified individual and settlement simulation without requiring physical entities or loaded chunks.

Preserve relevant identities, resources, relationships, production, movement, and projects.

### Global

Aggregated simulation of registered distant regions, demographics, economics, political activity, and international relations.

Do not simulate an infinite number of undiscovered regions.

Do not force-load chunks to execute regional or global simulation.

Transitions between levels must preserve identities, resources, inventory, ownership, and economic state.

Prevent duplicated NPCs, duplicated goods, duplicated money, and repeated production.

Use a Single Writer architecture.

The Minecraft server thread owns authoritative state and world mutations.

Asynchronous computation is permitted only through controlled tasks using safe immutable snapshots and validated results.

Start with simple execution and introduce concurrency where justified.

Never access unsafe Minecraft world state from worker threads.

## 6. Native Minecraft persistence

Use standard Minecraft persistence mechanisms available in the target version.

Use native world saved data, entity data, player data, codecs, and other supported mechanisms as appropriate.

Do not implement a separate custom filesystem database, custom storage engine, or external persistence service.

Implement:

- Persistent typed identities.
- Versioned data schemas.
- Data migration.
- Dirty-state tracking.
- Validation and reconciliation.
- Save and reload support.
- Recovery of incomplete operations where native persistence permits it.

Treat Minecraft world saves and Everworld state consistency as a critical engineering concern.

Design economic and inventory operations to be idempotent where necessary.

Do not claim absolute crash atomicity across independent native Minecraft saves unless verified.

Document actual recovery guarantees and limitations.

## 7. Initial world generation

Default initial world state: developed civilization.

Default settlement density: balanced.

Default development speed: balanced.

Default political activity: dynamic.

Generate a partially civilized world containing independent settlements, towns, cities, capitals, basic kingdoms, trade connections, and wilderness.

Initialize registered regions progressively as the world becomes known.

Integrate existing vanilla and compatible modded settlements where possible.

Do not generate the entire world in advance.

Do not generate fictional historical events before the player's first entry into the world.

The initial civilization is a starting state, not a simulated prehistory.

Support conservative initialization in existing worlds.

Never assume existing player structures are safe to replace.

## 8. Living inhabitants

Use vanilla-style Villagers with varied textures and regional clothing.

Each managed NPC must have a persistent identity independent of its current physical entity representation.

Support:

- Procedural names.
- Age and life stage.
- Family and household.
- Residence.
- Profession.
- Skills.
- Personality attributes.
- Needs.
- Employment.
- Property.
- Savings and inventory.
- Citizenship.
- Cultural identity.
- Social relationships.
- Reputation.

Use vanilla NPC behavior, Brain, Goals, navigation, and schedules as the foundation.

Extend vanilla behavior only where necessary for Everworld functionality.

Do not implement a separate universal Utility AI engine or LLM-based NPC decision system.

Use straightforward rules for abstract NPC activity.

Support natural demographic development, families, children, aging, inheritance, employment changes, migration, retirement, and balanced mortality.

Default aging multiplier: 4:1.

Prevent uncontrolled vanilla breeding from conflicting with managed population simulation.

Implement meaningful relationships between family members, friends, neighbors, colleagues, employers, competitors, and political actors.

Provide contextual procedural dialogue using actual available NPC knowledge and current world state.

Do not make NPCs omniscient.

Support hiring workers and companions.

## 9. Settlements and territory

Support organic settlement development.

Settlement categories:

- Camp.
- Hamlet.
- Village.
- Large Village.
- Town.
- City.
- Metropolis.

Population thresholds are guidelines rather than the only growth requirement.

Capital is a political designation, not a separate population tier.

Support settlement specialization based on geography, resources, trade, population, and available infrastructure.

Implement territorial ownership with:

- Wilderness.
- Settlement territory.
- Residential plots.
- Commercial plots.
- Agricultural land.
- Industrial land.
- Public land.
- Government land.
- Protected land.

Support ownership, purchase, sale, rent, inheritance, and legal transfer.

Allow players to establish their own settlements.

Allow NPC colonization and settlement founding.

Implement settlement administration, treasury, population, housing, employment, food availability, security, infrastructure, development projects, and economic conditions.

Support direct management and delegated management.

Support settlement decline, abandonment, recovery, and resettlement.

Do not automatically erase abandoned settlements.

## 10. Construction and infrastructure

Implement gradual physical construction driven by actual needs, resources, funding, available land, and workers.

Use a construction project lifecycle:

```text
Planned
Validated
Funded
Supplied
Building
Completed
```

Also support paused, blocked, and cancelled projects.

Use data-driven building templates and regional architectural styles.

Support variations in size, rotation, material palettes, interiors, and wealth.

Support player-created structure templates using appropriate native Minecraft structure mechanisms.

Provide residential, agricultural, commercial, industrial, administrative, cultural, military, and transport buildings.

Implement dynamic roads and bridges.

Roads should influence movement and trade.

Avoid complex uncontrolled terrain modification.

For distant construction, simulate progress abstractly and reconcile physical changes when relevant chunks are loaded.

Do not charge resources twice during reconciliation.

Respect player claims, existing structures, block changes, containers, mechanisms, and protected areas.

Construction must pause when safe placement cannot be guaranteed.

Support maintenance and repair.

Do not introduce aggressive automatic decay of player buildings.

## 11. Economy and currency

Implement a real resource-based economy.

Universal physical currencies:

- Copper Coin.
- Silver Coin.
- Gold Coin.

Exchange ratios:

```text
1 Silver = 100 Copper
1 Gold = 100 Silver
1 Gold = 10,000 Copper
```

Use integer monetary accounting in Copper.

Do not use floating-point values for authoritative financial balances.

Prevent arithmetic overflow and invalid negative balances.

Preserve vanilla Emerald trading.

Do not allow uncontrolled coin crafting from ordinary ingots.

Implement controlled currency issuance and monetary circulation.

Support:

- Finite market inventories.
- Finite purchasing budgets.
- Dynamic supply and demand.
- Regional price differences.
- Seasonal effects.
- Transport costs.
- Taxes and customs duties.
- Competition.
- Reputation effects.
- Wholesale and retail trade.
- Interregional and international trade.
- Economic contracts.

Prices must react to actual conditions rather than arbitrary random changes.

Implement a centralized transaction service.

Physical coins, wallets, bank accounts, business cash, and treasuries must represent distinct holdings rather than duplicated balances.

Validate financial transactions, inventory transfers, permissions, prices, and available stock.

Provide economic auditing and conservation checks.

Preserve vanilla automation and crafting without allowing Everworld markets to become unlimited sources of money.

## 12. Professions, production, and enterprises

Support meaningful NPC employment and professions.

Include agricultural, extraction, crafting, construction, commercial, transport, service, security, knowledge, and government professions.

Implement production chains with:

- Input resources.
- Output resources.
- Workers.
- Required facilities.
- Production time.
- Tools and fuel where appropriate.
- Skills.
- Operating costs.

Examples:

```text
Wheat → Flour → Bread
Ore → Metal → Tools
Logs → Planks → Furniture
Wool → Fabric → Clothing
```

Use vanilla items wherever practical.

Introduce new items only when they support meaningful gameplay.

Implement private, family-owned, municipal, state-owned, and player-owned enterprises.

Support:

- Employment.
- Wages.
- Apprenticeship.
- Professional progression.
- Business budgets.
- Inventories.
- Production capacity.
- Expansion.
- Branches.
- Partnerships.
- Investments.
- Dividends.
- Bankruptcy.
- Recovery.

Support NPC managers and autonomous delegated business operation.

Production must consume actual resources and must not generate goods without defined inputs or valid resource-generation rules.

## 13. Banking, contracts, and public finance

Implement banking services in appropriate settlements.

Support accounts, deposits, withdrawals, savings, transfers, loans, and enterprise financing.

Banks must operate under meaningful financial constraints.

Do not allow unlimited money creation through lending.

Support debt repayment, default, restructuring, and reputation consequences.

Do not automatically seize ordinary player structures.

Implement contracts for goods, employment, production, construction, transportation, escort, and other relevant services.

Contracts must have defined parties, obligations, payment, status, and completion conditions.

Allow players to create contracts.

Implement dynamic taxation, tariffs, rent, settlement budgets, state budgets, public expenses, infrastructure spending, and military expenses.

Support natural economic crises, shortages, bankruptcy, recovery, and migration.

## 14. States, politics, and diplomacy

Implement basic states.

The initial supported political structures are independent settlements and simple kingdoms.

Do not introduce an unnecessarily large catalogue of complex government types.

Support:

- State formation and dissolution.
- Capitals.
- Flags and banners.
- Procedural cultures.
- Cultural identity and traditions.
- Rulers and councils.
- Regional governors.
- Local administration.
- Political offices.
- Political interest groups.
- Leadership changes.
- Elections where applicable.
- Succession.
- Dynasties.
- Political crises.
- Laws.
- Citizenship.
- Reputation.
- Titles.

Political actors must be connected to actual NPCs, interests, resources, and institutions.

Implement meaningful diplomacy based on interests, trust, trade, security, territorial claims, and political conditions.

Support negotiations, proposals, counteroffers, agreements, alliances, international organizations, trade agreements, non-aggression agreements, peace treaties, and territorial arrangements.

Do not make all political actors instantly aware of distant events.

Information should spread through travelers, couriers, letters, announcements, and relevant communication channels.

Allow players to pursue political careers in existing states or establish their own state.

Support delegated government management.

## 15. Military and justice

Implement balanced military activity.

Support guards, patrols, infantry, archers, cavalry, commanders, mercenaries, and logistical support where appropriate.

Use vanilla-compatible equipment and combat behavior.

Military units must depend on recruitment, wages, food, equipment, and supplies.

Support mobilization, physical encounters, abstract distant conflicts, occupation, negotiation, peace, and recovery.

Wars must have meaningful causes and consequences.

Avoid constant arbitrary warfare.

Do not permit unrestricted destruction of protected player structures.

Separate territorial control, legal sovereignty, and private property.

Implement contextual justice:

- Witnesses.
- Reported offenses.
- Theft.
- Assault.
- Property damage.
- Smuggling.
- Contract violations.
- Fines.
- Compensation.
- Wanted status.
- Guard responses.
- Citizenship and legal consequences.

Avoid forced prolonged player imprisonment.

## 16. World Alive and transport

Implement real NPC journeys with persistent travelers, origins, destinations, purposes, and routes.

Support:

- Merchants.
- Travelers.
- Migrants.
- Workers.
- Couriers.
- Diplomats.
- Patrols.
- Explorers.
- Adventurers.
- Refugees.
- Colonists.

Implement a logical transport network integrated with physical roads and infrastructure.

Routes must consider distance, terrain, safety, weather, travel costs, and available infrastructure.

Implement full caravans with actual cargo, participants, contracts, guards, costs, destinations, and economic consequences.

Support pack animals, carts, carriages, and merchant vessels.

Transport must be functional, not merely decorative.

Implement transport companies, warehouses, transport contracts, and delegated logistics management.

Support passenger routes and tickets.

Allow optional paid accelerated travel between appropriate known destinations.

Do not alter global multiplayer time for one player's accelerated journey.

Implement migration and colonization expeditions.

Implement temporary camps, inns, taverns, stables, trading posts, watchtowers, harbors, and roadside infrastructure.

Implement organic encounters based on actual world conditions.

Examples include delayed caravans, damaged bridges, lost travelers, stranded merchants, migrant families, and contract disputes.

Implement festivals, fairs, cultural celebrations, and settlement events.

Implement balanced road danger, bandits, smuggling, and security responses.

Implement lightweight wildlife simulation without replacing vanilla spawning systems.

Implement postal services, letters, couriers, and delayed delivery.

Support NPC adventurers and companions.

Preserve important vanilla exploration opportunities and unique loot for players.

Do not duplicate cargo, participants, or transport assets when changing simulation levels.

## 17. Calendar and seasons

Implement a persistent server-authoritative calendar.

Default configuration:

```text
Spring: 30 days
Summer: 30 days
Autumn: 30 days
Winter: 30 days
Year: 120 days
```

Preserve vanilla daylight duration.

Support configurable season length.

Use a monotonic simulation calendar.

Sleeping should advance the relevant elapsed simulation time without executing an uncontrolled burst of skipped physical ticks.

Handle time commands, server pauses, restarts, and multiplayer correctly.

Do not advance a closed world.

Implement gradual seasonal transitions:

- Vegetation colors.
- Autumn leaf effects.
- Snow.
- Ice.
- Thawing.
- Seasonal particles.
- Seasonal ambient sounds.

Implement regional climate zones.

Climate should consider biome, altitude, season, time of day, weather, and regional conditions.

Implement local weather, weather fronts, and forecasts within the capabilities of the target Minecraft version.

Avoid destructive weather modifications.

Respect player structures, redstone, farms, and vanilla mechanisms.

## 18. Atmospheric survival

Default survival difficulty: atmospheric.

Temperature should add meaningful atmosphere and preparation without making ordinary Minecraft survival unnecessarily frustrating.

Implement:

- Ambient temperature.
- Body temperature.
- Thermal comfort.
- Clothing insulation.
- Separate clothing and armor slots.
- Wet clothing.
- Drying.
- Shelter.
- Heating.
- Room insulation.
- Heat accumulation.
- Cooling through shade, water, appropriate clothing, and other natural methods.
- Optional warming and cooling food or drinks.

Do not introduce a mandatory separate thirst meter.

Extreme temperatures may cause balanced survival consequences.

Avoid constant damage or excessive micromanagement.

NPCs must respond to seasonal conditions through appropriate clothing, schedules, shelter, and resource preparation.

Implement seasonal agriculture, regional crop productivity, and greenhouse support.

Preserve ordinary vanilla farming functionality.

Settlements should prepare winter reserves.

Seasonal changes must influence production, consumption, prices, travel, and economic activity.

## 19. Player freedom and progression

The player starts with the normal vanilla Minecraft beginning.

Do not introduce mandatory character creation, starting professions, starting scenarios, or classes.

Support natural skill progression through relevant activities.

Skill bonuses should remain modest and must not lock vanilla gameplay behind progression requirements.

Support:

- Employment and professions.
- Independent work.
- Contracts.
- Personal finances.
- Bank accounts.
- Property ownership.
- Buying, selling, and renting real estate.
- Enterprise creation.
- Business networks.
- Partnerships.
- Investments and dividends.
- Settlement founding.
- Budget management.
- Political careers.
- Citizenship.
- Titles.
- Military service.
- Recruitment and command.
- Social relationships.
- Friendship and competition.
- Optional marriage and family.
- Inheritance and heirs.

Keep vanilla player death and respawn as the default.

Provide optional Dynasty mode with clearly defined inheritance and succession behavior.

Support direct management, strategic management, and autonomous delegated management.

Allow the player to leave their business or settlement and continue ordinary Minecraft exploration.

Provide a personal Everworld Journal, optional goals, and progress tracking.

Do not introduce a mandatory campaign or victory condition.

## 20. Simple chronicles and cultural events

Keep this subsystem intentionally small.

The approved historical scope is:

- History begins when the player first enters the world.
- No generated prehistory.
- No separate historical eras.
- One objective history.
- Short factual historical records.
- Simple procedural text templates.
- English and Ukrainian localization.
- Dynamic cultural celebrations.
- No invented historical legends.

Do not implement:

- A comprehensive causal historical event archive.
- Historical biographies.
- Historical family-tree archives.
- Historical settlement statistics.
- Historical atlases or border timelines.
- Newspaper issue archives.
- A custom archaeology system.
- Item provenance history.
- Player historical legacy tracking.
- A custom book publishing system.
- Research or restoration gameplay.
- Complex museum, library, or archive management.
- A dedicated long-term historical storage engine.

Simple monuments and commemorative structures may exist as cultural content without introducing rejected historical management systems.

Current family relationships, succession, inheritance, political dynasties, and operational news remain part of their respective gameplay systems.

Do not confuse operational simulation events with a persistent historical archive.

## 21. User interface and visual identity

Visual style: Vanilla Medieval Minimalism.

Implement a shared native Minecraft UI library.

Themes:

- Vanilla.
- Everworld Dark.
- Parchment.

Default theme: Everworld Dark.

Use native Minecraft GUI rendering.

Do not embed web technologies.

Use 16×16 textures.

Do not introduce custom UI animations.

Respect GUI Scale, different resolutions, accessibility settings, keyboard navigation where practical, and Reduced Motion.

Support Resource Packs.

Implement English and Ukrainian localization for all user-facing content.

### Seasonal HUD

Implement a compact customizable HUD positioned in the upper-right by default.

Display relevant information such as season, day within season, time, temperature, and thermal comfort.

Provide basic position, visibility, scale, and appearance settings.

Avoid overlap with vanilla HUD and Xaero's interfaces.

### Everworld Journal

Implement one central journal with contextual screens for relevant player activities.

Include personal information, goals, employment, finances, property, enterprises, contracts, settlements, politics, social relationships, and messages as appropriate.

Do not create disconnected duplicate interfaces.

### NPC interaction

Use vanilla-style NPC interaction screens.

Support contextual names, relevant information, dialogue, trade, employment, contracts, and available interactions.

### Management interfaces

Implement functional screens for:

- Markets and trading.
- Banking.
- Contracts.
- Enterprises.
- Employees.
- Property.
- Settlements.
- State administration.
- Delegation.
- Military management where applicable.

Display actual authoritative state.

Do not use hardcoded demonstration values.

### Clothing

Provide a separate clothing inventory tab or native-compatible screen.

Clothing must coexist with armor and ordinary inventories.

### Planning Mode

Implement visualization of plots, ownership boundaries, planned buildings, and construction areas.

Planning visualization must not mutate the world until a validated action is performed.

### Notifications

Implement contextual notifications, a notification center, and relevant summaries.

Avoid excessive notification spam.

### Maps

Do not implement a standalone Everworld map.

Integrate with Xaero's Minimap and Xaero's World Map through supported mechanisms.

Verify actual available integration APIs.

If polygon overlays or political borders are unsupported, use supported markers and textual information instead.

Do not introduce fragile unsupported integration hacks.

### Settings

Provide configurable key bindings, client settings, server settings, performance profiles, HUD settings, themes, and optional Mod Menu integration.

## 22. Networking and security

Implement server-authoritative multiplayer from the beginning.

Clients submit validated requests and display server-provided state.

Never trust client-provided financial balances, ownership, political authority, inventory changes, or contract completion.

Implement bounded network payloads, protocol validation, permissions, and relevant rate limits.

Use snapshots, state deltas, pagination, and scoped subscriptions.

Do not transmit the complete world simulation to every player.

Support integrated singleplayer servers and dedicated servers.

Avoid loading client-only classes on dedicated servers.

Protect administrative commands.

## 23. Data-driven content

Use JSON and Data Packs for configurable gameplay definitions.

Support definitions for:

- Commodities.
- Professions.
- Production recipes.
- Enterprise types.
- Buildings.
- Structure templates.
- Cultures.
- Governments.
- Laws.
- Contracts.
- Climate zones.
- Seasonal rules.
- Clothing.
- NPC names.
- Dialogue templates.
- Festivals.
- Events.

Implement schema validation, identifier validation, reference validation, and understandable error messages.

Use stable resource identifiers.

Avoid hardcoding all gameplay content in Java.

Handle data reload safely.

Provide a documented content creation workflow.

## 24. Compatibility

Everworld is intended to complement the owner's Next Vanilla 26.1 Fabric modpack.

Important compatibility targets include:

- Fabric API.
- Mod Menu.
- Sodium.
- Lithium.
- Iris.
- Voxy.
- Euphoria Patcher.
- Xaero's Minimap.
- Xaero's World Map.
- Terralith.
- Incendium.
- Nullscape.
- Towns and Towers.
- Dungeons and Taverns and its installed addons.
- Structory.
- Moogs structures.
- AmbientSounds.
- AppleSkin.
- Traveler's Backpack.
- InfiniteTrading.
- RightClickHarvest.
- FallingTree.
- HealingCampfire.
- BetterGrassify.
- Windy.
- Punchy.
- ShoulderSurfing.
- FancyMenu.

Inspect the actual available modpack manifest or installed JARs when accessible.

Do not invent installed versions.

Make integrations optional and capability-aware.

Everworld must remain functional without optional integration targets.

Preserve vanilla and modded world generation wherever possible.

Avoid replacing entire vanilla subsystems unnecessarily.

Verify shader and rendering compatibility for seasonal effects.

Prevent InfiniteTrading from turning Everworld markets into unlimited economic resources.

If a compatibility target is unavailable in the execution environment, document it as unverified rather than claiming compatibility.

## 25. Performance

Performance is a first-class requirement.

Use adaptive simulation budgets and configurable performance profiles.

Initial engineering targets:

- 20 TPS under reasonable tested conditions.
- Approximately 3–5 ms synchronous Everworld work per tick in the balanced profile.
- Zero forced chunk loading for background simulation.

These are targets, not guaranteed results.

Implement:

- Spatial indexing.
- Bounded pathfinding.
- Scheduled updates.
- Batched operations.
- Dirty-state tracking.
- Bounded queues.
- Adaptive detail levels.
- Controlled entity materialization.
- Incremental construction.
- Profiling and metrics.

Do not scan the entire world every tick.

Do not create one thread per NPC.

Do not spawn thousands of physical entities to represent distant population.

Do not silently delete persistent NPCs to meet performance limits.

Ensure deferred tasks remain consistent and eventually receive processing.

Measure actual performance and report the test environment and scenario.

## 26. Simulation Lab

Provide a headless simulation tool or test harness capable of exercising domain simulation without a graphical Minecraft client.

Use it to inspect population development, production, resource circulation, market behavior, settlement growth, migration, political activity, and economic stability.

Provide configurable seeds and simulation durations.

Use reproducible scenarios.

Keep the lab lightweight and useful for development.

Do not introduce a separate production service or application framework.

## 27. Testing

The approved primary automated testing strategy is Unit tests and Minecraft GameTest.

Use Unit tests for domain rules, calculations, state transitions, validation, and critical invariants.

Use GameTest for actual Minecraft interactions where supported.

Use the Simulation Lab for reproducible long-running simulation checks.

Perform practical startup, save/reload, dedicated-server, multiplayer, and compatibility smoke checks when the environment permits.

Critical verification scenarios:

- A world starts successfully with Everworld.
- A dedicated server starts without client-only class failures.
- NPC identities survive save and reload.
- NPC representation transitions do not duplicate entities or resources.
- Calendar progression survives restarts.
- Seasons change correctly.
- Clothing and armor coexist.
- Temperature reacts to environmental conditions.
- Market transactions transfer money and goods correctly.
- Production consumes defined inputs.
- Enterprises pay workers and manage inventories.
- Construction respects resources and protected structures.
- Settlement ownership remains consistent.
- Caravans transport actual cargo.
- Political and economic systems interact meaningfully.
- Player businesses can operate through delegation.
- Native persistence handles interrupted operations as safely as supported.
- Client requests cannot bypass server permissions.
- All implemented screens display real state.
- English and Ukrainian localization are available.
- The final distributable JAR builds successfully.

Do not fabricate passing tests.

Do not hide skipped or unavailable verification.

## 28. Diagnostics

Implement useful administrative commands under the `/everworld` namespace.

Include capabilities for:

- Engine status.
- Simulation statistics.
- Pause and resume.
- Controlled simulation stepping.
- NPC inspection.
- Settlement inspection.
- Territory inspection.
- Economy auditing.
- Performance reporting.
- Content validation.
- Diagnostic export.

Use appropriate Minecraft permission checks.

Expose useful metrics for simulation timing, entity counts, registered population, pending tasks, construction, economy, transport, and data consistency.

Avoid excessive logging during normal gameplay.

## 29. Documentation

Create and maintain:

```text
README.md
AGENTS.md
CHANGELOG.md

docs/
├── VISION.md
├── GAME-DESIGN.md
├── ARCHITECTURE.md
├── SIMULATION.md
├── DATA-MODEL.md
├── PERSISTENCE.md
├── NETWORKING.md
├── PERFORMANCE.md
├── COMPATIBILITY.md
├── CONTENT-CREATION.md
├── TESTING.md
├── ROADMAP.md
├── IMPLEMENTATION-STATUS.md
├── USER-GUIDE.md
└── FINAL-REPORT.md
```

Document approved requirements, actual implementation, architecture decisions, configuration, controls, build instructions, gameplay instructions, testing, and limitations.

AGENTS.md must preserve the project's engineering rules for future coding sessions.

IMPLEMENTATION-STATUS.md must be updated throughout execution.

Do not fill documentation with descriptions of functionality that does not exist.

## 30. Internal implementation sequence

Execute the work through dependency-aware internal milestones:

1. Environment verification and project bootstrap.
2. Core architecture, simulation, persistence, configuration, and networking.
3. Calendar, seasons, climate, clothing, and survival.
4. Persistent inhabitants, vanilla behavior integration, and social systems.
5. Settlements, territory, ownership, and administration.
6. Currency, markets, banking, contracts, and public finance.
7. Professions, production, employment, and enterprises.
8. Construction, infrastructure, and settlement development.
9. Caravans, transport, migration, companions, and world activity.
10. States, politics, diplomacy, military, and justice.
11. Player progression, careers, property, family, and management.
12. Simple chronicles and cultural events.
13. Complete native UI, localization, integration, performance, and release verification.

Integrate and test each milestone before building dependent systems.

Do not postpone all UI, persistence, or testing work until the end.

Do not require owner approval between ordinary internal milestones.

Ask the owner only when a genuinely blocking decision cannot be resolved from the approved requirements or when a material scope change is necessary.

## 31. Scope conflict resolution

The latest explicit owner decisions take precedence over earlier design proposals.

In particular:

- Use native Minecraft persistence only.
- Use vanilla NPC behavior with minimal necessary extensions.
- Do not implement a custom universal Utility AI.
- Use Unit and GameTest as primary automated test categories.
- Retain the headless Simulation Lab.
- Keep states basic.
- Keep historical functionality minimal.
- Do not implement a standalone map.
- Do not implement UI animations.
- Use only 16×16 textures.
- Implement the mod as one comprehensive assignment.
- Produce one mod JAR.
- Do not perform Git mutations.

If a requirement is technically impossible with the target version, investigate supported alternatives.

Do not silently remove, replace, or substantially redefine an approved gameplay system.

Document unresolved conflicts and limitations.

## 32. Definition of Done

The project is complete only when:

- The repository contains a reproducible Minecraft 26.1.2 Fabric mod build.
- The approved gameplay systems are implemented and integrated.
- The mod can be installed and played.
- The simulation produces meaningful independent world activity.
- Persistent state works across save and reload.
- Singleplayer and dedicated-server support are implemented.
- User interfaces operate on actual game state.
- English and Ukrainian localization are present.
- Automated tests have been executed and results recorded.
- Critical compatibility and performance limitations are documented.
- A distributable JAR exists.
- Documentation accurately describes the implementation.
- No unfinished critical functionality is represented as complete.

Do not substitute empty interfaces, TODO-only classes, mock services, decorative features, or disconnected demonstrations for actual gameplay systems.

## 33. Final deliverables

Provide:

1. Complete source code in the repository.
2. Reproducible Gradle build.
3. Distributable Everworld JAR.
4. Unit and GameTest suites.
5. Headless Simulation Lab.
6. Default gameplay content.
7. English and Ukrainian localization.
8. Native Minecraft interfaces.
9. Complete project documentation.
10. Final implementation and verification report.

The final report must distinguish:

- Fully implemented and verified functionality.
- Implemented but not fully verified functionality.
- Partial functionality.
- Missing functionality.
- Technical blockers.
- Compatibility limitations.
- Actual test results.
- Actual performance measurements.
- Exact build artifact path.
- Installation instructions.
- Manual acceptance scenarios.
- Remaining owner decisions, if any.

If the execution session ends before completion, leave the repository in a coherent state and provide exact continuation instructions.

Do not claim that the entire mod is finished unless the Definition of Done is satisfied.

Begin by inspecting the repository and verifying the target Minecraft/Fabric development environment. Then proceed with implementation.

**Everworld — The world lives beyond you.**