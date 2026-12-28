# State and constraints
Simulation owns the clock, append-only town list, derived cell index, player accounts, villager contacts and latest 64 events. Indices in events and shipments require stable town order. A shipment removes eight loaves from origin stock immediately. A town tracks population, leader, founder, housing, stocks, cash, trade relations and one optional bakery.

Each player UUID maps to wallet, bank, sales, clothing and warmth. Copper is the unit. Town registration issues 100 per starting resident. The world cap and maximum initial population bound total issuance to 2,048,000. The audit sums treasuries, bakery cash, citizen savings, player accounts and outstanding physical value with checked arithmetic. It cannot count or authenticate every item in the world. Lost coins remain outstanding. Creative copies and inventory editing are outside the trust model.

An observed villager UUID maps to a persistent contact ID, name and home cell. The cap is 8,192 contacts. There is no identity transfer during conversion or respawn.

The ledger also counts 20 copper per open Order. Fulfilled player orders retain eight wheat for one collection. Town orders add wheat directly to grain stock. An order blocks replacement until closed or collected.

Schema 3 adds household UUIDs, an optional parent, work day, skill, health, a founder workshop, active shipment carrier, pack health, expedition, loan and wetness. Worksite escrow, expedition funds and outstanding item value count in the ledger. A debt is a claim on existing funds and is excluded from the monetary sum. The borrower stores a cell key referencing the issuing town. Body maps, navigation and daily scheduling cursors for active entities are transient.

The physical worker recipe charges three grain and one treasury copper per loaf, at most once per citizen per simulation day. Skills cap at 100. Death transfers savings to the first remaining household member or the treasury. A courier death returns bread and cancels that shipment. A pack death delays delivery by two days. Replacing a pack animal costs four loaves on dispatch.

Schema 4 adds district stock flows, survey results, a list of up to 24 municipal projects per town, paid and placed stages, job and home references, government, fines, titles and bakery capital. Municipal projects must satisfy 0 ≤ placed ≤ paid ≤ 18 and reserved = 18 − paid. Each start commits 12 timber. Survey and active-entity runtime scheduling are separate. A household UUID in a home records occupancy. A workplace references its most recent worker. An 8×8 deed key packs signed plot coordinates, distinct from a 512×512 region key.

Food accounting counts grain, three units per loaf, resident supplies, shipments, migrating stock and bakery inventory. Harvest and external wheat sales to town enter the ledger. Consumption, exports to players, festivals, feed and provisions leave it. Player-to-player contract items remain outside this boundary. District.balanced checks forestry, mining, forge fuel, tools and textile conversions separately. These counters cannot detect every possible inventory or physical block exploit.
