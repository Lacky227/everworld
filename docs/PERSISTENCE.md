# Native saves
Overworld SavedData type everworld:world uses a list of JSON string segments in native NBT. Schema 3 stores the simulation and omits transient runtime rules, time samples and request counters. The loader reconstructs the cell index and backlog, checks ledger totals, stock signs, citizen uniqueness and shipment targets. Operator pause is persistent.

The GameTest world writes dimensions/minecraft/overworld/data/everworld/world.dat. Back up the entire world before changing versions. Unknown schemas trigger the rejected-data guard. Schema 1 upgrades with empty order books. Schema 2 assigns households in pairs, restores initial health and sets an unresolved surface height. Existing shipments without drivers finish abstractly. Alpha 2 saves are incompatible with alpha 1. Native error handling may substitute fresh data after read failures. Stop and restore a backup on any load error.

Inventory and world saves can land independently. In-process daily watermarks and clearing delivered shipments protect normal execution only. No transaction journal recovers cross-save interruptions. Do not use for a public economy.

The schema 3 reader retains the original list of strings if JSON parsing or domain validation throws. It pauses the simulation, disables world actions and operator resume, logs the failure and returns those same pages on encode. This guard starts only after the native string-list codec succeeds. It cannot repair unreadable native NBT, roll back chunk writes or guarantee atomicity with player inventories.

A persisted workshop tracks block count, reserved wages and owner. Preview does not place blocks. Each placement verifies previously placed blocks and remaining space. Unexpected block changes block progress. Review the site before resuming. There is no automatic demolition, recovery of missing materials or reconciliation of independent chunk and economy save timestamps.
