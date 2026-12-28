# Playing the alpha
Press J after the first server report. Change the binding in Controls. The Journal shows local time, comfort, wallet, bank, sales, population, leader, local news and food stocks. Theme, HUD position and scale cycle on click and persist in config/everworld-hud.txt. The HUD is hidden while a screen is open.

* Hold wheat and sell one for two copper. Buy bread at the displayed market price with an empty inventory slot. Markets have finite budgets and stock.
* Deposit or withdraw ten copper. In survival, convert wallet funds into coins worth 1, 100 or 10,000. Hold one to redeem. No coin recipes are registered.
* Hold ordinary white wool and toggle the coat. Keep a free slot to remove it. The coat influences comfort separately from armor. Water and rain cool you. Shelter moderates the effect. Extreme temperatures do no damage.
* In wilderness hold 16 oak logs and found a camp. This records a founder and creates a regional market. A separate founder workshop requires preview and authorization. Municipal projects can start automatically. No general land protection is granted.
* Hold a furnace and run `/everworld bakery` with 20 copper to open a local bakery. One is allowed per town. A worker buys grain, bakes, and sells into local demand. Surplus above invested capital returns to your wallet. Inspect with `/everworld business`.
* Crouch and interact with a villager empty-handed for a local remark. Vanilla behavior continues.

Operators can run `/everworld admin status`, `audit`, `pause`, `step`, `resume` and `length 30` under the same admin prefix. Step advances one simulation day while paused. Status shows cumulative day, town count, issued funds, ledger difference, last synchronous Everworld tick callback time in nanoseconds and pause state.

## Contracts
In survival, use Contracts & bakery in the Journal. Post reserves 20 copper for eight wheat. A different player holding eight plain wheat can deliver in the same region and receive the escrow and one reputation point. Collect with a free slot. Unfilled orders refund at the seven-day deadline. Towns can request grain during shortages. Each town has one order slot. Creative players can inspect accounts but cannot transact.

## Visiting and building
Open J, then Contracts & bakery, then Settlement & building. Travel near the listed X and Z coordinates on the surface. Named residents appear when nearby space is available. Interact for household size, role and skill. They use daytime work targets and return toward home at night. Ordinary villagers retain their existing interaction and emerald trades.

To build, found your own camp on level ground with 16 oak logs. Choose an unobstructed patch you own. Preview targets the spot four blocks ahead, within 16 blocks of the anchor. The site must be five by five on dirt, grass blocks or podzol with four blocks of clear air. The preview closes the Journal and marks the posts, roof and table with particles. No blocks change during planning.

Reopen the page within ten blocks of the center and supply 12 more oak logs. The town reserves 18 copper. Stay nearby during daylight and keep the footprint clear. Workers earn one copper per successful placement. Pause, resume or cancel from the same screen. Cancellation releases unused wages to the treasury. It consumes the logs and leaves existing construction in place. No third-party claim integration is present.

## Loans
Earn a reputation point by fulfilling a contract. Select Borrow 20 on the contracts page at a funded settlement. The treasury keeps a reserve of five copper per resident. One loan per municipality and one per player can be active. Repay up to 22 copper from the wallet within 30 days. Extend once for two extra copper and 15 more days. Default costs two reputation and leaves debt outstanding. No property is seized.

The nearest registered center within 32 horizontal blocks takes priority over the cell market. If you dismantle the completed workshop, the next nearby inspection suspends its bonus. Replace the original logs, plank roof and table to restore it. The simulation does not force-load a site to inspect it.

## Watching a town grow
Try a fresh, open grassy area. Stay near the market center in daylight. Press J → Contracts & bakery → Town ledger. Check population against capacity, jobs, timber, funds and progress. No founder is needed. Watch for a timber frame and a roof. A stair marks housing, a composter marks a farm and a crafting table marks a mill. Other cores include a loom, smithing table, inn slab or watch fence. These are small open shelters. Do not block the workers or place anything in the footprint. Slopes, tall vegetation and existing structures can leave a town without a usable plot.

Each new project consumes 12 municipal timber and reserves 18 copper while leaving five per resident. Founders can toggle new planning. Existing obligations remain. Away from the area, previously surveyed land can be developed while someone plays in the world. On return, paid progress may exceed placed progress while workers put up the structure. A damaged building stops contributing once inspected. Restore the original blocks to reactivate it.

## Town ledger pages
* **Plots and leases** acts on the 8×8 cell under your feet. An unclaimed plot costs 24 copper once a town exists. A listed title costs 30. Offer a 30-day rental for 10 or list for sale. A local tax comes out of proceeds. During a lease the tenant holds project permission. Zoning cycles through residential, commercial, agricultural, industrial and protected. Protected excludes Everworld projects. Other designations are labels. Deeds do not prevent ordinary Minecraft block edits.
* **Council** shows local government, tax, guards and your fines. Join with at least one reputation point and no unpaid fines. Killing a resident in sight of another awake local witness can cost ten copper and three reputation. A staffed watch can deny bread purchases until you pay.
* **Bakery investment** lets the owner pause or resume, add ten copper in funding or offer a single partner stake. A partner pays ten and receives one copper from profit on every third qualifying sale. The owner receives remaining dividends. Each twenty invested allows another daily batch. Production waits when the town has sufficient bread or cannot pay. The bakery runs without its owner online while the simulation advances.
