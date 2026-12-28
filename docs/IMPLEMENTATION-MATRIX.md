# Implementation matrix

The numbered sections refer to [the approved requirements](GAME-DESIGN.md). Complete applies only to the named requirement. Partial indicates a working subset. Missing indicates no working implementation. Unverified means evidence is insufficient. No row waives the rest of its section.

| Section | Requirement | State | Evidence or gap |
|---|---|---|---|
| 1–4 | Single Fabric project, Java 25, 26.1.2, split client, one mod JAR | Complete | Wrapper and artifact inspection |
| 3–4 | Optional participation and vanilla compatibility | Partial | No forced class, story or database. NPC behavior interactions still need pack testing |
| 4 | Modular architecture and typed commands, identifiers and events | Partial | Java domain separated from adapters, many UUIDs and command strings remain |
| 5 | Single writer, clock, bounded scheduling and spatial index | Partial | Server tick, cell map, caps and daily cursor. Active work has no wall-clock limit |
| 5 | Active, regional and global reconciliation | Partial | Resident bodies and regional journeys. No separate aggregate global tier |
| 6 | Native data and schema upgrades | Partial | WorldData, codes 1–3, storage reopen and NBT tests. Interrupted inventory operations unresolved |
| 7 | Progressive developed world | Partial | Seeded market cells and wilderness. No generated cities, capitals, village adoption or initial kingdoms |
| 8 | Named villagers with persistent identity | Partial | Resident, Active and PhysicalTest. Existing villagers use independent contacts |
| 8 | Family, aging, inheritance, needs and skills | Partial | Shared household, one parent, food, work skill, savings transfer. No full relationships or personalities |
| 8 | Controlled breeding of managed bodies | Complete | Resident.canBreed returns false, vanilla contacts unaffected |
| 8 | Local dialogue and hiring | Partial | Local food remarks and roles. No hiring or companion commands |
| 9 | Founding, settlement tiers, land and administration | Partial | Founder ownership, housing, treasury, food, market, workshop. No plot leases or settlement tiers |
| 9, 16 | Migration and resettlement | Partial | Expedition transports existing citizens to small or deserted towns. No wilderness colonization |
| 10 | Physical projects, safe building and planning | Partial | Founder workshop, previews, obstruction checks and paid stages. No third-party claims, roads, bridges, repair or template packs |
| 11 | Copper ledger, three denominations, finite prices and audit | Partial | Transfer tests. No minted coin authenticity or independent physical item census |
| 11 | Taxes, tariffs, competition, wholesale and international trade | Missing | Only local pricing and inter-town shipments |
| 12 | Production, enterprises, delegation and wages | Partial | Grain, communal food, owner bakery, automatic purchases and dividends. No branches or partnerships |
| 13 | Banking and contracts | Partial | Deposit, withdrawal and escrow wheat orders. Municipal loans, default and one extension. No dedicated project finance |
| 14 | Basic government | Partial | Leadership changes and founder authority. No state institutions, councils or dynasties |
| 14 | Diplomacy, treaties and organizations | Missing | Trade relationship counters only |
| 15 | Military and contextual justice | Missing | No recruitment, law enforcement, battles or occupation |
| 16 | Caravans and travelers | Partial | Named courier, llama, finite cargo and migrating party. No vehicles, guards, routing network or freight contracts |
| 16 | Passenger travel, posts, camps, bandits, wildlife and adventurers | Missing | No transport services |
| 17 | Calendar, season duration and sleep | Partial | Configurable monotonic clock with capped forward jumps. Multiplayer time changes need more tests |
| 17–18 | Climate, weather, snow and foliage | Partial | Air temperature, moving thermal variation, precipitation and particles. No vegetation tint, ice, thaw, forecast or ambient sound |
| 18 | Comfort, clothing, heating and shelter | Partial | Wetness, drying, separate wool slot, overhead cover and local heat. No room flood fill or clothing layers |
| 18 | Atmospheric profile without damage | Complete | Comfort changes no health, hunger or vanilla daylight rules |
| 18 | Agriculture and reserves | Partial | Seasonal regional yields and finite storage. No greenhouse mechanics |
| 19 | Careers, skills, personal property and management | Partial | Sales, contract reputation, bakery and camp ownership. No career trees or succession |
| 19 | Player marriage, heirs and optional Dynasty mode | Missing | Vanilla death behavior retained |
| 20 | Simple chronicles and cultural celebrations | Partial | Local factual records capped at 64 and festival food use. No physical celebration |
| 21 | Native Journal, HUD, themes and bilingual resources | Partial | Client entrypoint, buttons, configurable HUD, translations. Specialized management and accessible scaling incomplete |
| 21 | Xaero integrations and Mod Menu | Missing | No standalone map |
| 22 | Scoped updates, permission checks, rate limiting | Partial | Report v3 and server command checks. No subscriptions or deltas |
| 23 | Data packs | Partial | Validated harvest and first names. Other definitions fixed |
| 24 | Next Vanilla and optional targets | Unverified | No installed pack available in inspected locations |
| 25 | 20 TPS and 3–5 ms budget | Unverified | Lab excludes client and world costs |
| 26 | Configurable headless Lab | Complete | Seed and days, real Simulation, per-day ledger assertion |
| 27 | Unit, GameTest and acceptance | Partial | See TESTING and FINAL-REPORT for executed scenarios |
| 28 | Operator diagnostics | Partial | Pause, step, status, audit and season length. No export or full inspections |
| 29–33 | Documentation, release and acceptance | Partial | Source and alpha artifact available. Definition of Done remains open |
