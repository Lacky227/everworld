# Native saves
Overworld SavedData type everworld:world uses a list of JSON string segments in native NBT. Schema 2 stores the simulation and omits transient runtime rules, time samples and request counters. The loader reconstructs the cell index and backlog, checks ledger totals, stock signs, citizen uniqueness and shipment targets. Operator pause is persistent.

The GameTest world writes dimensions/minecraft/overworld/data/everworld/world.dat. Back up the entire world before changing versions. Unknown schemas fail decoding. Schema 1 upgrades with empty order books. Native error handling may substitute fresh data after read failures. Stop and restore a backup on any load error.

Inventory and world saves can land independently. In-process daily watermarks and clearing delivered shipments protect normal execution only. No transaction journal recovers cross-save interruptions. Do not use for a public economy.
