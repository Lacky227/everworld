# Networking
A client sends ordinary Brigadier commands. The server derives the player, current region, inventory, prices and balances. Player actions require a living non-spectator in the overworld. At most eight requests per player per 20-tick window share capacity with villager interactions. Admin commands require LEVEL_ADMINS.

The clientbound everworld:report_v2 payload contains scalar personal and regional values and bounded leader and event strings. It is sent every 20 ticks and after actions to capable players. No remote simulation or other accounts are sent. The client discards its report on disconnect. Snapshots may be one second stale. There are no deltas or paginated management queries yet.
