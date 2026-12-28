# Measurements and limits
Linux x86-64, AMD Ryzen 7 4800H, Corretto 25.0.5.1. The seed 42 lab with 100 towns ran 1,200 days including audit and console reporting in 345.16 ms with orders enabled. Day 1,200 had 1,868 residents, 65,290 bread, 1,335 aggregate relationship points and 124,000 copper. This single-process sample excludes Minecraft and has no warmup or statistical confidence bounds.

The clock and town sweep use a soft 3 ms target, shortened to 1 ms after a slow sample. A visit can exceed budget. Network reports, save encoding and operator commands are outside that timer. No profile selector or measured 20 TPS guarantee. A GameTest run logged a delay of 51 ticks while running fixtures including synchronous disk IO. The cause has not been isolated. Measure steady-state and save spikes separately on a real server.

The cap is 64 residents per town. Index lookup uses a pair of signed cell coordinates packed into one long. Storage validation and serialization scale with the whole registered state. No chunk tickets, pathfinding or automatic block placements are issued.
