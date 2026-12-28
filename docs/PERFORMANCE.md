# Alpha 3 measurements

Java 25, offline Gradle 9.7.1, four Gradle workers. The clean build with the seed 42 Lab took 36 seconds. The expanded persistence run took 23 seconds including 2.428 seconds reported for 11 server tests. The graphical client task under Xvfb with software rendering took 158 seconds. During shutdown the integrated server logged a 2,105 ms delay (42 ticks). The display reported an unavailable cursor shape, an anisotropic filtering option error and missing narrator library. The run does not establish a 20 TPS guarantee, frame rate, memory ceiling or compliance with the 3–5 ms simulation target.

## Simulation Lab

Each row uses 100 settlements, 24 supplied survey candidates per town, ten bakeries capitalized out of municipal funds, and daily checks on copper, grain equivalents and district stocks. Run `./gradlew lab --args="7331 40000"` with the desired seed and day count. Times below use direct Java with a 512 MiB heap and compiled main and test classes. They include reporting and assertion costs. The longest run overlapped graphical verification.

| Seed | Days | Time ms | People | Bread | Projects started | Functional homes | Jobs | Unemployed | Moves | Empty towns | Copper |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 7 | 4,800 | 2,112 | 2,995 | 110,010 | 969 | 431 | 1,165 | 215 | 0 | 0 | 138,000 |
| 42 | 4,800 | 2,197 | 2,796 | 102,448 | 944 | 419 | 1,090 | 150 | 0 | 0 | 124,000 |
| 7331 | 40,000 | 27,152 | 6,116 | 226,860 | 1,911 | 1,322 | 2,698 | 1,465 | 34 | 1 | 120,100 |

Seed 42 repeated inside Gradle in 2,298 ms with matching endpoint counters. No measured drift occurred. Seed 7331 averaged about 0.68 ms per simulated day across all 100 towns. It produced 29,715 timber, 6,270 garments and 2,969 tools cumulatively. At the end 82 settlements met city thresholds, 14 metropolis, two camp and one hamlet. There were 23 two-town kingdoms, three other trade agreements, 5,018 in cumulative council revenue and 71,674,288 in district operating wages. Payroll is a flow of reused copper. No treasury ended empty.

## Interpretation
Before adjustment, the long run lost all 100 populations as adult labor fell behind consumption. Tying growth to adult availability and increasing field coverage with tools reversed that result. The revised long run is near the 6,400 population cap. Trade relations and migration are weak compared with the earlier alpha 2 run of 6,552 moves. The lab fixtures and production rules changed between releases. A trial with speculative baking depleted all ten firms. Demand gating preserved 200 total cash across ten bakeries in each final run, with zero below batch cost, but only 37 sales and 37 dividends combined in each scenario. Local abundance suppresses wholesale demand. This is a balance issue.

The authority on stock flow is the simulation. No physical trees, ores, inventories or chunk writes are counted by the Lab. The fixture excludes terrain, navigation, NBT, packet and rendering costs. Repeat under multiple real clients, profile the active survey and construction checks and measure tick distributions and save pauses before a performance claim.
